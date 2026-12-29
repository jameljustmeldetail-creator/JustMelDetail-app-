package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.security.MessageDigest
import kotlin.math.*

private const val GRAVITY_FT_S2 = 32.174
private const val LIVE_LOAD_FACTOR = 0.88

private val SURFACE_MU = mapOf(
    "dry" to 0.70,
    "wet" to 0.40,
    "gravel" to 0.35,
    "snow" to 0.20,
    "black_ice" to 0.12
)

private val BRAKE_EFFICIENCY = mapOf(
    "air" to 1.00,
    "electric_over_hydraulic" to 0.95,
    "electric" to 0.85,
    "none" to 0.55
)

private data class AikenCorridorZone(
    val name: String,
    val lat: Double,
    val lon: Double,
    val clearanceWarning: String
)

private val AIKEN_ZONES = listOf(
    AikenCorridorZone("Silver Bluff Studio Base (29803)", 33.5418, -81.7219, "Studio clearance verified"),
    AikenCorridorZone("South Boundary / Hitchcock Woods", 33.5462, -81.7134, "Low canopy branches — check 13'6\" rig height"),
    AikenCorridorZone("Bruce's Field / Aiken Horse Park", 33.5245, -81.7031, "Flat gravel & paved staging — UNKNOWN bridge weight eastbound"),
    AikenCorridorZone("New Ellenton / SRS Corridor", 33.4215, -81.6865, "Open highway — watch crosswinds"),
    AikenCorridorZone("Tryon Equestrian Corridor (TIEC, NC)", 35.2912, -82.1344, "Saluda Grade -6% downgrade — brake check mandatory")
)

private data class StoppingMetricsResult(
    val status: String,
    val combinedWeightLbs: Int,
    val effectiveMu: Double,
    val netDecelFps2: Double,
    val stoppingDistanceFt: Double?,
    val stoppingTimeSec: Double?,
    val reason: String? = null,
    val auditHashShort: String
)

private fun computeStoppingMetrics(
    speedMph: Double,
    roadGradePct: Double,
    surfaceState: String,
    brakeType: String,
    liveLoadActive: Boolean,
    towLbs: Int,
    trailerLbs: Int,
    reactionSec: Double = 1.50
): StoppingMetricsResult {
    val combinedLbs = (towLbs + trailerLbs).coerceAtLeast(1)
    val mu = SURFACE_MU[surfaceState] ?: 0.40
    val trailerEff = BRAKE_EFFICIENCY[brakeType] ?: 0.85
    val vFps = speedMph * 5280.0 / 3600.0
    val theta = atan(roadGradePct / 100.0)

    val towShare = towLbs.toDouble() / combinedLbs
    val trailerShare = trailerLbs.toDouble() / combinedLbs
    val unitBrakeEff = (towShare * 1.00) + (trailerShare * trailerEff)
    val loadMod = if (liveLoadActive) LIVE_LOAD_FACTOR else 1.00
    val effectiveMu = mu * unitBrakeEff * loadMod
    val netDecelFps2 = GRAVITY_FT_S2 * (effectiveMu * cos(theta) + sin(theta))

    val rawInput = "$speedMph|$roadGradePct|$surfaceState|$brakeType|$liveLoadActive|$towLbs|$trailerLbs"
    val hashHex = MessageDigest.getInstance("SHA-256")
        .digest(rawInput.toByteArray())
        .joinToString("") { "%02x".format(it) }
        .take(12)

    if (netDecelFps2 <= 0.25) {
        return StoppingMetricsResult(
            status = "FAIL_CLOSED_RUNAWAY_RISK",
            combinedWeightLbs = combinedLbs,
            effectiveMu = effectiveMu,
            netDecelFps2 = netDecelFps2,
            stoppingDistanceFt = null,
            stoppingTimeSec = null,
            reason = "Downgrade ($roadGradePct%) on '$surfaceState' exceeds safe combined rig+tow braking traction.",
            auditHashShort = hashHex
        )
    }

    val actuationLag = if (brakeType == "none") 0.0 else 0.35
    val totalDelay = reactionSec + actuationLag
    val reactionDist = vFps * totalDelay
    val brakingDist = (vFps * vFps) / (2.0 * netDecelFps2)
    val brakingTime = vFps / netDecelFps2

    return StoppingMetricsResult(
        status = "ESTIMATED_OK",
        combinedWeightLbs = combinedLbs,
        effectiveMu = (effectiveMu * 1000).roundToInt() / 1000.0,
        netDecelFps2 = (netDecelFps2 * 100).roundToInt() / 100.0,
        stoppingDistanceFt = ((reactionDist + brakingDist) * 10).roundToInt() / 10.0,
        stoppingTimeSec = ((totalDelay + brakingTime) * 100).roundToInt() / 100.0,
        auditHashShort = hashHex
    )
}

private fun encodeGeohash(lat: Double, lon: Double, precision: Int = 6): String {
    val base32 = "0123456789bcdefghjkmnpqrstuvwxyz"
    var latMin = -90.0
    var latMax = 90.0
    var lonMin = -180.0
    var lonMax = 180.0
    var isEven = true
    var bit = 0
    var ch = 0
    val sb = StringBuilder()

    while (sb.length < precision) {
        if (isEven) {
            val mid = (lonMin + lonMax) / 2.0
            if (lon >= mid) {
                ch = ch or (1 shl (4 - bit))
                lonMin = mid
            } else {
                lonMax = mid
            }
        } else {
            val mid = (latMin + latMax) / 2.0
            if (lat >= mid) {
                ch = ch or (1 shl (4 - bit))
                latMin = mid
            } else {
                latMax = mid
            }
        }
        isEven = !isEven
        if (bit < 4) {
            bit++
        } else {
            sb.append(base32[ch])
            bit = 0
            ch = 0
        }
    }
    return sb.toString()
}

private fun haversineMiles(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val rMiles = 3958.8
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2.0) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
    return 2 * rMiles * asin(sqrt(a))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RigSafetyScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    var speedMph by remember { mutableFloatStateOf(55f) }
    var gradePct by remember { mutableFloatStateOf(-6f) }
    var surfaceState by remember { mutableStateOf("wet") }
    var brakeType by remember { mutableStateOf("electric") }
    var liveLoadActive by remember { mutableStateOf(true) }
    var usingActualScaleWeight by remember { mutableStateOf(false) }
    var towWeightInput by remember { mutableStateOf("11500") }
    var trailerWeightInput by remember { mutableStateOf("16000") }
    var selectedZoneIndex by remember { mutableIntStateOf(1) }

    val towLbs = towWeightInput.toIntOrNull()?.coerceAtLeast(3000) ?: 11500
    val trailerLbs = trailerWeightInput.toIntOrNull()?.coerceAtLeast(1000) ?: 16000

    val result = remember(
        speedMph, gradePct, surfaceState, brakeType, liveLoadActive, towLbs, trailerLbs
    ) {
        computeStoppingMetrics(
            speedMph = speedMph.toDouble(),
            roadGradePct = gradePct.toDouble(),
            surfaceState = surfaceState,
            brakeType = brakeType,
            liveLoadActive = liveLoadActive,
            towLbs = towLbs,
            trailerLbs = trailerLbs
        )
    }

    val studio = AIKEN_ZONES.first()
    val targetZone = AIKEN_ZONES[selectedZoneIndex]
    val geohashCell = remember(targetZone) { encodeGeohash(targetZone.lat, targetZone.lon, 6) }
    val distanceMiles = remember(targetZone) {
        ((haversineMiles(studio.lat, studio.lon, targetZone.lat, targetZone.lon) * 10).roundToInt() / 10.0)
    }
    val dispatchFee = remember(distanceMiles) {
        ((distanceMiles * 1.25 * 100).roundToInt() / 100.0)
    }

    Scaffold(
        containerColor = ForestBlack,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Rig Physics & Safety Gate",
                            color = Ivory,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Combined GCWR Stopping + Geohash Dispatch",
                            color = AntiqueBrass,
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("rig_safety_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Ivory
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestBlack)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(ForestBlack),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Output Summary Card
            item {
                val isRunaway = result.status == "FAIL_CLOSED_RUNAWAY_RISK"
                Surface(
                    color = Charcoal,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, if (isRunaway) WarningAmber else AntiqueBrass),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isRunaway) WarningAmber.copy(alpha = 0.2f) else AntiqueBrass.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (isRunaway) "FAIL-CLOSED: RUNAWAY RISK" else "ESTIMATED • AUDIT ${result.auditHashShort}",
                                    color = if (isRunaway) WarningAmber else AntiqueBrass,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${result.combinedWeightLbs} lbs GCWR",
                                color = Linen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (isRunaway) {
                            Text(
                                text = result.reason ?: "Stopping capacity exceeded.",
                                color = WarningAmber,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Stopping Distance (EST.)", color = Linen, fontSize = 11.sp)
                                    Text(
                                        text = "${result.stoppingDistanceFt} ft",
                                        color = Ivory,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Stopping Time (EST.)", color = Linen, fontSize = 11.sp)
                                    Text(
                                        text = "${result.stoppingTimeSec} s",
                                        color = AntiqueBrass,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Text(
                                text = "Effective Friction: ${result.effectiveMu} • Net Decel: ${result.netDecelFps2} ft/s² • Surface: ${surfaceState.uppercase()}",
                                color = Linen,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Physics Controls Card
            item {
                Surface(
                    color = Charcoal,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Combined Rig Parameters",
                            color = AntiqueBrass,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Speed: ${speedMph.roundToInt()} mph",
                            color = Ivory,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Slider(
                            value = speedMph,
                            onValueChange = { speedMph = it },
                            valueRange = 15f..75f,
                            colors = SliderDefaults.colors(thumbColor = AntiqueBrass, activeTrackColor = AntiqueBrass)
                        )

                        Text(
                            text = "Road Grade: ${gradePct.roundToInt()}% (${if (gradePct < 0) "Downgrade" else "Upgrade/Flat"})",
                            color = Ivory,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Slider(
                            value = gradePct,
                            onValueChange = { gradePct = it },
                            valueRange = -12f..6f,
                            colors = SliderDefaults.colors(thumbColor = AntiqueBrass, activeTrackColor = AntiqueBrass)
                        )

                        Text("Surface Classification (Preserves Gravel Distinctly)", color = Linen, fontSize = 12.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SURFACE_MU.keys.forEach { surface ->
                                val selected = surfaceState == surface
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { surfaceState = surface },
                                    color = if (selected) AntiqueBrass else ForestBlack,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (selected) AntiqueBrass else BorderColor)
                                ) {
                                    Text(
                                        text = surface.replace("_", " ").uppercase(),
                                        color = if (selected) ForestBlack else Ivory,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Text("Trailer Brake System", color = Linen, fontSize = 12.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BRAKE_EFFICIENCY.keys.forEach { brake ->
                                val selected = brakeType == brake
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { brakeType = brake },
                                    color = if (selected) AntiqueBrass else ForestBlack,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (selected) AntiqueBrass else BorderColor)
                                ) {
                                    Text(
                                        text = brake.replace("_", " ").uppercase(),
                                        color = if (selected) ForestBlack else Ivory,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = towWeightInput,
                                onValueChange = { towWeightInput = it },
                                label = { Text("Tow Vehicle (lbs)") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AntiqueBrass,
                                    unfocusedBorderColor = BorderColor,
                                    focusedLabelColor = AntiqueBrass,
                                    unfocusedLabelColor = Linen,
                                    focusedTextColor = Ivory,
                                    unfocusedTextColor = Ivory
                                )
                            )
                            OutlinedTextField(
                                value = trailerWeightInput,
                                onValueChange = { trailerWeightInput = it },
                                label = { Text("Trailer (lbs)") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AntiqueBrass,
                                    unfocusedBorderColor = BorderColor,
                                    focusedLabelColor = AntiqueBrass,
                                    unfocusedLabelColor = Linen,
                                    focusedTextColor = Ivory,
                                    unfocusedTextColor = Ivory
                                )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { liveLoadActive = !liveLoadActive },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Live Equine Load Surge Factor (0.88)", color = Ivory, fontSize = 12.sp)
                            Switch(
                                checked = liveLoadActive,
                                onCheckedChange = { liveLoadActive = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ForestBlack, checkedTrackColor = AntiqueBrass)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { usingActualScaleWeight = !usingActualScaleWeight },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Verified Scale Weight (vs GVWR Estimate)", color = Ivory, fontSize = 12.sp)
                            Switch(
                                checked = usingActualScaleWeight,
                                onCheckedChange = { usingActualScaleWeight = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ForestBlack, checkedTrackColor = AccentEmerald)
                            )
                        }
                    }
                }
            }

            // Spatial Indexing (Geohash Cell + Aiken Dispatch)
            item {
                Surface(
                    color = Charcoal,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Aiken Spatial Cell Index (Geohash + Exact Haversine)",
                            color = AntiqueBrass,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AIKEN_ZONES.forEachIndexed { idx, zone ->
                                val selected = selectedZoneIndex == idx
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedZoneIndex = idx },
                                    color = if (selected) AntiqueBrass else ForestBlack,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (selected) AntiqueBrass else BorderColor)
                                ) {
                                    Text(
                                        text = zone.name.substringBefore(" ("),
                                        color = if (selected) ForestBlack else Ivory,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            color = ForestBlack,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Geohash-6 Cell ID: $geohashCell", color = AntiqueBrass, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Straight-Line Distance from Studio: $distanceMiles mi • Est. Mobilization ($1.25/mi): $$dispatchFee", color = Ivory, fontSize = 12.sp)
                                Text("Corridor Status: ${targetZone.clearanceWarning}", color = WarningAmber, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Independent Safety & QA Gate
            item {
                Surface(
                    color = Charcoal,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Independent Safety & QA Verifier Gate",
                            color = WarningAmber,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        SafetyGateRow("Weight Source", if (usingActualScaleWeight) "VERIFIED SCALE" else "UNKNOWN (Using GVWR Estimate)", usingActualScaleWeight)
                        SafetyGateRow("Bridge / Vertical Clearance", "UNKNOWN (Unrecorded bridge ≠ safe)", false)
                        SafetyGateRow("SatWeave / NWS Weather Feed", "UNVERIFIED (Offline device mode)", false)
                        SafetyGateRow("Human Approval Required", "MANDATORY BEFORE DISPATCH", false)
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyGateRow(label: String, status: String, isVerified: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Linen, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(
            text = status,
            color = if (isVerified) AccentEmerald else WarningAmber,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
