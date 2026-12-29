package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AuditCatalog
import com.example.data.AuditCheckEntity
import com.example.data.ProfileAuditOption
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuditAndNewsletterViewModel
import com.example.ui.viewmodel.DraftUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditScreen(
    viewModel: AuditAndNewsletterViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val checks by viewModel.auditChecks.collectAsStateWithLifecycle()
    val followUps by viewModel.followUps.collectAsStateWithLifecycle()
    val draftState by viewModel.followUpDraftState.collectAsStateWithLifecycle()
    val aiDraft by viewModel.generatedFollowUpNote.collectAsStateWithLifecycle()

    var selectedOptionCode by remember { mutableStateOf("1") }

    // Option 3 drafter state
    var jobTitle by remember { mutableStateOf("3-Horse Slant Gooseneck — Wash & Protect") }
    var scopeNotes by remember { mutableStateOf("On-site water & power verified; exterior foam wash, roof rinse, wheel degreasing, spray sealant applied.") }
    var operationalNote by remember { mutableStateOf("Completed Wash & Protect scope at client barn in Aiken, SC. Site utilities and water drainage verified. No surface damage noted.") }
    var reviewReferralDraft by remember { mutableStateOf("Thank you for trusting JustMelDetail with your rig today! Attached are your watermarked before/after photos. If you have a moment, we'd appreciate an honest review on Google—no pressure, and separate from any future updates.") }
    var watermarkApplied by remember { mutableStateOf(false) }
    var scopeVerified by remember { mutableStateOf(false) }
    var promoSeparated by remember { mutableStateOf(true) }
    var ownerApproved by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(aiDraft) {
        aiDraft?.let { (opNote, revDraft) ->
            operationalNote = opNote
            reviewReferralDraft = revDraft
            viewModel.clearGeneratedFollowUp()
        }
    }

    Scaffold(
        containerColor = ForestBlack,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Profile & Directory Audit",
                            color = Ivory,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Aiken, SC • JustMelDetail Governance Menu",
                            color = AntiqueBrass,
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("audit_back_button")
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
            // Option Selector Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuditCatalog.options.forEach { option ->
                        val isSelected = selectedOptionCode == option.code
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedOptionCode = option.code }
                                .testTag("audit_option_tab_${option.code}"),
                            color = if (isSelected) AntiqueBrass else Charcoal,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isSelected) AntiqueBrass else BorderColor)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "[${option.code}] " + when (option.code) {
                                        "1" -> "Owned Profiles"
                                        "2" -> "3rd-Party Directories"
                                        else -> "Post-Job Follow-Up"
                                    },
                                    color = if (isSelected) ForestBlack else Ivory,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            val currentOption = AuditCatalog.options.first { it.code == selectedOptionCode }
            val optionChecks = checks.filter { it.optionCode == currentOption.code }

            // Option Header & Unverified Guardrail Card
            item {
                AuditOptionHeaderCard(option = currentOption, checks = optionChecks)
            }

            // Prerequisites Section
            item {
                Text(
                    text = "Prerequisites",
                    color = AntiqueBrass,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            val prereqs = optionChecks.filter { it.category == "PREREQUISITE" }
            items(prereqs, key = { it.checkKey }) { check ->
                AuditCheckRow(
                    check = check,
                    onToggle = { viewModel.toggleAuditCheck(check.checkKey, !check.isChecked) }
                )
            }

            // Next Actions Section
            item {
                Text(
                    text = "Next Actions",
                    color = AntiqueBrass,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            val actions = optionChecks.filter { it.category == "NEXT_ACTION" }
            items(actions, key = { it.checkKey }) { check ->
                AuditCheckRow(
                    check = check,
                    onToggle = { viewModel.toggleAuditCheck(check.checkKey, !check.isChecked) }
                )
            }

            // Option 3 Interactive Post-Job Operational Note & Review/Referral Drafter
            if (currentOption.code == "3") {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Charcoal,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Post-Job Operational Note & Review/Referral Studio",
                                color = Ivory,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            // Watermark Standard Copy Card
                            Surface(
                                color = ForestBlack,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "WATERMARK STANDARD",
                                            color = AntiqueBrass,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = AuditCatalog.WATERMARK_STANDARD,
                                            color = Ivory,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            copyToClipboard(context, "Watermark", AuditCatalog.WATERMARK_STANDARD)
                                            statusBanner = "Watermark standard copied"
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Copy", color = AntiqueBrass, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = jobTitle,
                                onValueChange = { jobTitle = it },
                                label = { Text("Completed Job / Rig") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = auditTextFieldColors(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = scopeNotes,
                                onValueChange = { scopeNotes = it },
                                label = { Text("Verified Utilities, Access & Scope Facts") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = auditTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                minLines = 2
                            )

                            // AI Draft Button
                            Button(
                                onClick = { viewModel.draftFollowUpWithAi(jobTitle, scopeNotes) },
                                enabled = draftState !is DraftUiState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("draft_followup_ai_button")
                            ) {
                                if (draftState is DraftUiState.Loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = ForestBlack,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Drafting with AI...", color = ForestBlack, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ForestBlack, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Draft Factual Note & Review Ask with AI", color = ForestBlack, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (draftState is DraftUiState.Error) {
                                Text(
                                    text = (draftState as DraftUiState.Error).message,
                                    color = WarningAmber,
                                    fontSize = 12.sp
                                )
                            }

                            OutlinedTextField(
                                value = operationalNote,
                                onValueChange = { operationalNote = it },
                                label = { Text("Factual Operational Note") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = auditTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                minLines = 3
                            )

                            OutlinedTextField(
                                value = reviewReferralDraft,
                                onValueChange = { reviewReferralDraft = it },
                                label = { Text("Review / Referral Request (Separate from Promos)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = auditTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                minLines = 3
                            )

                            // Compliance toggles
                            ComplianceToggleRow(
                                label = "Job completed & utilities/scope verified",
                                checked = scopeVerified,
                                onCheckedChange = { scopeVerified = it }
                            )
                            ComplianceToggleRow(
                                label = "Watermark applied to before/after photos",
                                checked = watermarkApplied,
                                onCheckedChange = { watermarkApplied = it }
                            )
                            ComplianceToggleRow(
                                label = "Feedback/review ask kept separate from promotional opt-ins",
                                checked = promoSeparated,
                                onCheckedChange = { promoSeparated = it }
                            )
                            ComplianceToggleRow(
                                label = "Owner approval granted by Jamel \"Mel\" Tyler",
                                checked = ownerApproved,
                                onCheckedChange = { ownerApproved = it }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.saveFollowUp(
                                            jobTitle = jobTitle,
                                            watermarkApplied = watermarkApplied,
                                            scopeVerified = scopeVerified,
                                            operationalNote = operationalNote,
                                            reviewDraft = reviewReferralDraft,
                                            promoSeparated = promoSeparated,
                                            approvedByOwner = ownerApproved
                                        )
                                        statusBanner = "Saved to Room Audit Vault"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("save_followup_button")
                                ) {
                                    Text("Save Draft", color = ForestBlack, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val shareText = buildString {
                                            appendLine("JustMelDetail Post-Job Follow-Up")
                                            appendLine("Job: $jobTitle")
                                            appendLine("Watermark: ${AuditCatalog.WATERMARK_STANDARD}")
                                            appendLine()
                                            appendLine("Operational Note:")
                                            appendLine(operationalNote)
                                            appendLine()
                                            appendLine("Review / Referral Request:")
                                            appendLine(reviewReferralDraft)
                                        }
                                        sharePlainText(context, "JustMelDetail Follow-Up Draft", shareText)
                                    },
                                    border = BorderStroke(1.dp, AntiqueBrass),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("share_followup_button")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share", color = AntiqueBrass, fontWeight = FontWeight.Bold)
                                }
                            }

                            statusBanner?.let {
                                Text(text = it, color = AccentEmerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                if (followUps.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Follow-Up Drafts (${followUps.size})",
                            color = Ivory,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(followUps, key = { it.id }) { item ->
                        Surface(
                            color = Charcoal,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.jobTitle,
                                        color = Ivory,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { viewModel.deleteFollowUp(item.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete draft", tint = WarningAmber)
                                    }
                                }
                                Text(
                                    text = if (item.approvedByOwner) "OWNER APPROVED • Watermark: ${item.watermarkApplied}" else "UNVERIFIED DRAFT • Pending Owner Review",
                                    color = if (item.approvedByOwner) AccentEmerald else WarningAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(text = item.operationalNote, color = Linen, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditOptionHeaderCard(
    option: ProfileAuditOption,
    checks: List<AuditCheckEntity>
) {
    val completedCount = checks.count { it.isChecked }
    val totalCount = checks.size.coerceAtLeast(1)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Charcoal,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.45f))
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
                    color = AntiqueBrass.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "OPTION ${option.code}",
                        color = AntiqueBrass,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "$completedCount / $totalCount Checked",
                    color = if (completedCount == totalCount) AccentEmerald else Linen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = option.title,
                color = Ivory,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Resource: ${option.resource}",
                color = Linen,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                option.tags.forEach { tag ->
                    Surface(
                        color = ForestBlack,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Text(
                            text = tag,
                            color = Linen,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            option.unverifiedFlags.forEach { flag ->
                Surface(
                    color = WarningAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Text(
                            text = "UNVERIFIED: $flag",
                            color = WarningAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditCheckRow(
    check: AuditCheckEntity,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .testTag("audit_check_${check.checkKey}"),
        color = Charcoal,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (check.isChecked) AccentEmerald.copy(alpha = 0.5f) else BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = check.isChecked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = AccentEmerald,
                    uncheckedColor = Linen,
                    checkmarkColor = ForestBlack
                )
            )
            Text(
                text = check.description,
                color = if (check.isChecked) Ivory else Linen,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ComplianceToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Linen,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ForestBlack,
                checkedTrackColor = AccentEmerald
            )
        )
    }
}

@Composable
private fun auditTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AntiqueBrass,
    unfocusedBorderColor = BorderColor,
    focusedLabelColor = AntiqueBrass,
    unfocusedLabelColor = Linen,
    focusedTextColor = Ivory,
    unfocusedTextColor = Ivory,
    cursorColor = AntiqueBrass
)

internal fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

internal fun sharePlainText(context: Context, subject: String, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share via"))
}
