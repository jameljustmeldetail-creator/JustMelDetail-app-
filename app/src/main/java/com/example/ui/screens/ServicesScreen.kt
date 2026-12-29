package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun ServicesScreen(onBookService: (String, String, Double) -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Automotive Fleet, 1: Equestrian Rigs, 2: Master Agreement

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Service Cards & Rate Schedule",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Aiken, SC 29803 & Surrounding Equestrian Corridors • Founder: Jamel \"Mel\" Tyler",
                color = TextSecondary,
                fontSize = 12.sp
            )

            // Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabButton(
                    title = "Automotive Fleets",
                    selected = selectedTab == 0,
                    modifier = Modifier.weight(1f)
                ) { selectedTab = 0 }
                TabButton(
                    title = "Equestrian Rigs",
                    selected = selectedTab == 1,
                    modifier = Modifier.weight(1f)
                ) { selectedTab = 1 }
                TabButton(
                    title = "Agreement",
                    selected = selectedTab == 2,
                    modifier = Modifier.weight(1f)
                ) { selectedTab = 2 }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectedTab == 0) {
                item {
                    Text(
                        text = "Commercial Automotive Fleet Subscriptions",
                        color = PrimaryGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    PricingCard(
                        title = "Tier 1: Basic Fleet Wash & Vacuum",
                        price = "$65 – $95 / vehicle / month",
                        cadence = "Bi-weekly service (2x per month)",
                        features = listOf(
                            "Exterior foam wash & streak-free window cleaning",
                            "Wheel, tire, and rim degreasing with tire shine",
                            "Interior cab wipe-down, dash dust, and complete vacuuming",
                            "12-month fixed pricing lock for fleet contract accounts"
                        ),
                        onBook = { onBookService("Automotive Fleet", "Tier 1 Basic Wash", 80.0) }
                    )
                }

                item {
                    PricingCard(
                        title = "Tier 2: Full Maintenance Retainer",
                        price = "$120 – $180 / vehicle / month",
                        cadence = "Bi-weekly wash + Monthly Deep Detail",
                        features = listOf(
                            "All Tier 1 basic wash & vacuum features",
                            "Monthly interior steam cleaning & deep sanitization",
                            "Leather seat conditioning & vinyl UV barrier application",
                            "Paint decontamination spray sealant refresh",
                            "Priority off-hours/weekend scheduling to prevent downtime"
                        ),
                        onBook = { onBookService("Automotive Fleet", "Tier 2 Full Maintenance", 150.0) }
                    )
                }
            } else if (selectedTab == 1) {
                item {
                    Text(
                        text = "Equestrian Trailer & Heavy Rig Services",
                        color = PrimaryCyan,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    RigPricingCard(
                        service = "Wash & Protect (Linear Foot)",
                        rate = "$15 – $22 / linear foot",
                        details = "Hand wash exterior, roof rinse, wheel degreasing, spray sealant protection.",
                        onBook = { onBookService("Equestrian Trailer", "Wash & Protect (24ft)", 450.0) }
                    )
                }

                item {
                    RigPricingCard(
                        service = "Decontamination & Acid Wash / Polish",
                        rate = "$25 – $35+ / linear foot",
                        details = "Removal of heavy aluminum oxidation, rust streaks, road tar, and metal brightener finish.",
                        onBook = { onBookService("Equestrian Trailer", "Decontamination & Acid Wash", 720.0) }
                    )
                }

                item {
                    RigPricingCard(
                        service = "Stall Sanitize & Mat Power-Wash",
                        rate = "$120 – $200 flat fee / trailer",
                        details = "Power-washing rubber floor mats, equine stall bio-security disinfectant washdown.",
                        onBook = { onBookService("Equestrian Trailer", "Stall Sanitize & Power-Wash", 160.0) }
                    )
                }

                item {
                    RigPricingCard(
                        service = "Living Quarters Deep Clean",
                        rate = "$150 – $350 flat fee",
                        details = "Interior cabin deep clean, bathroom/kitchenette sanitization, upholstery steam clean.",
                        onBook = { onBookService("Equestrian Trailer", "Living Quarters Deep Clean", 275.0) }
                    )
                }

                item {
                    RigPricingCard(
                        service = "Show-Ready Monthly Subscription",
                        rate = "$175 – $325 / month per rig",
                        details = "1x monthly full exterior wash/sealant refresh of dually truck + horse trailer, wheel detailing, stall wipe-down.",
                        onBook = { onBookService("Equestrian Trailer", "Show-Ready Monthly Sub", 250.0) }
                    )
                }
            } else {
                item {
                    AgreementCard()
                }
            }
        }
    }
}

@Composable
fun TabButton(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) PrimaryGold else DarkSurfaceVariant
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = title,
            color = if (selected) DarkBackground else TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PricingCard(title: String, price: String, cadence: String, features: List<String>, onBook: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = price, color = PrimaryGold, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = cadence, color = TextSecondary, fontSize = 12.sp)

            Divider(color = BorderColor)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                features.forEach { feature ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(16.dp))
                        Text(text = feature, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            }

            Button(
                onClick = onBook,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select & Book This Tier", color = DarkBackground, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RigPricingCard(service: String, rate: String, details: String, onBook: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, PrimaryCyan.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = service, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = rate, color = PrimaryCyan, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = details, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)

            Button(
                onClick = onBook,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select & Book Service", color = DarkBackground, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AgreementCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Master Fleet & Equine Agreement Summary", color = PrimaryGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Key terms governing all JustMelDetail commercial and equine services in Aiken, SC:",
                color = TextSecondary,
                fontSize = 12.sp
            )

            val terms = listOf(
                "1. Scope & On-site Priority: Scheduled mobile washing and preventive surface maintenance at Client's Aiken farm/facility, including off-hours/weekend servicing to eliminate downtime.",
                "2. 12-Month Rate Lock Guarantee: All service rates and monthly subscriptions established in Schedule A remain locked and fixed for 12 consecutive months.",
                "3. Pre-Authorization Limit ($300 Threshold): Client authorizes routine maintenance and detailing up to $300 per unit per event without phone tag. Specialized work >$300 requires prior digital approval.",
                "4. Invoicing & Net-30 Terms: Consolidated invoicing on the 1st of each calendar month. Remit payment within 30 days via ACH, check, or credit card.",
                "5. Cancellation Clause: Either party may terminate with 30 days written notice without penalty.",
                "6. Insurance & Liability: Full commercial general liability and garage-keepers liability coverage maintained at all times."
            )

            terms.forEach { term ->
                Text(text = term, color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
    }
}
