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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AuditCatalog
import com.example.data.NewsletterEditionEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuditAndNewsletterViewModel
import com.example.ui.viewmodel.DraftUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsletterScreen(
    viewModel: AuditAndNewsletterViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val editions by viewModel.newsletterEditions.collectAsStateWithLifecycle()
    val draftState by viewModel.newsletterDraftState.collectAsStateWithLifecycle()

    var selectedDeliverableTab by remember { mutableIntStateOf(0) }
    var selectedGranularity by remember { mutableStateOf("TOTAL") }
    var newEditionTopic by remember { mutableStateOf("") }
    var newFocusNotes by remember { mutableStateOf("") }
    var showAiGenerator by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    val activeEdition: NewsletterEditionEntity? = editions.firstOrNull()

    Scaffold(
        containerColor = ForestBlack,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Customer Newsletter Engine",
                            color = Ivory,
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Quiet Luxury • Aiken Heritage • Editorial QC",
                            color = AntiqueBrass,
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("newsletter_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Ivory
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAiGenerator = !showAiGenerator },
                        modifier = Modifier.testTag("toggle_ai_newsletter_generator")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Generate New Edition with AI",
                            tint = AntiqueBrass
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
            if (showAiGenerator) {
                item {
                    Surface(
                        color = Charcoal,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, AntiqueBrass),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Draft New Newsletter Edition (Privacy-Locked AI)",
                                color = AntiqueBrass,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "AI strictly uses verified Aiken business facts and flags missing details instead of inventing reviews, discounts, or jobs.",
                                color = Linen,
                                fontSize = 12.sp
                            )
                            OutlinedTextField(
                                value = newEditionTopic,
                                onValueChange = { newEditionTopic = it },
                                label = { Text("Edition Title / Season (e.g. Spring Aiken Steeplechase)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = newsletterFieldColors(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = newFocusNotes,
                                onValueChange = { newFocusNotes = it },
                                label = { Text("Verified Focus Notes (Services, Tips, Community)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = newsletterFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                minLines = 2
                            )
                            Button(
                                onClick = {
                                    viewModel.generateNewsletterEdition(newEditionTopic, newFocusNotes)
                                },
                                enabled = draftState !is DraftUiState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("generate_newsletter_button")
                            ) {
                                if (draftState is DraftUiState.Loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = ForestBlack,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Generating All 8 Deliverables...", color = ForestBlack, fontWeight = FontWeight.Bold)
                                } else {
                                    Text("Generate 8-Part Edition", color = ForestBlack, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (draftState is DraftUiState.Error) {
                                Text(
                                    text = (draftState as DraftUiState.Error).message,
                                    color = WarningAmber,
                                    fontSize = 12.sp
                                )
                            } else if (draftState is DraftUiState.Success) {
                                Text(
                                    text = (draftState as DraftUiState.Success).message,
                                    color = AccentEmerald,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            if (activeEdition != null) {
                // Masthead & Production Workflow Stepper
                item {
                    Surface(
                        color = Charcoal,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = AntiqueBrass.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = activeEdition.editionTitle.uppercase(),
                                        color = AntiqueBrass,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = if (activeEdition.ownerApproved) AccentEmerald.copy(alpha = 0.2f) else WarningAmber.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (activeEdition.ownerApproved) "OWNER APPROVED" else "AWAITING APPROVAL",
                                        color = if (activeEdition.ownerApproved) AccentEmerald else WarningAmber,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = activeEdition.subjectLine,
                                color = Ivory,
                                fontFamily = PlayfairDisplayFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Preview: ${activeEdition.previewText}",
                                color = Linen,
                                fontSize = 12.sp
                            )

                            HorizontalDivider(color = BorderColor)

                            Text(
                                text = "PRODUCTION WORKFLOW",
                                color = AntiqueBrass,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AuditCatalog.workflowStages.forEachIndexed { index, stage ->
                                    val isActive = index == activeEdition.workflowStageIndex
                                    val isCompleted = index < activeEdition.workflowStageIndex
                                    val blockedPublish = index >= 6 && !activeEdition.ownerApproved

                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                if (!blockedPublish) {
                                                    viewModel.updateNewsletterWorkflow(
                                                        id = activeEdition.id,
                                                        stageIndex = index,
                                                        ownerApproved = activeEdition.ownerApproved
                                                    )
                                                }
                                            },
                                        color = when {
                                            isActive -> AntiqueBrass
                                            isCompleted -> AccentEmerald.copy(alpha = 0.25f)
                                            else -> ForestBlack
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (blockedPublish) WarningAmber.copy(alpha = 0.4f) else BorderColor)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = stage,
                                                color = if (isActive) ForestBlack else if (isCompleted) AccentEmerald else Linen,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Deliverable Tabs
                item {
                    val tabs = listOf(
                        "Newsletter Copy",
                        "Email HTML",
                        "Web & Social",
                        "Fact-Check & Approval",
                        "Measure"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            val selected = selectedDeliverableTab == idx
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedDeliverableTab = idx }
                                    .testTag("newsletter_tab_$idx"),
                                color = if (selected) AntiqueBrass else Charcoal,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (selected) AntiqueBrass else BorderColor)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        color = if (selected) ForestBlack else Ivory,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Deliverable Content Panel
                item {
                    when (selectedDeliverableTab) {
                        0 -> DeliverableTextCard(
                            title = "Full Newsletter Copy (9 Editorial Sections)",
                            body = activeEdition.fullCopy,
                            onCopy = {
                                copyToClipboard(context, "Newsletter Copy", "${activeEdition.subjectLine}\n\n${activeEdition.fullCopy}")
                                copiedNotice = "Newsletter copy copied"
                            },
                            onShare = {
                                sharePlainText(context, activeEdition.subjectLine, activeEdition.fullCopy)
                            }
                        )
                        1 -> DeliverableTextCard(
                            title = "Email-Ready HTML Layout (#101A16 • #B69658 • #F1E9D8)",
                            body = activeEdition.emailHtmlLayout,
                            isMonospace = true,
                            onCopy = {
                                copyToClipboard(context, "Email HTML", activeEdition.emailHtmlLayout)
                                copiedNotice = "Email HTML copied"
                            },
                            onShare = {
                                sharePlainText(context, "${activeEdition.editionTitle} HTML", activeEdition.emailHtmlLayout)
                            }
                        )
                        2 -> DeliverableTextCard(
                            title = "Website / GBP / Social Adaptation",
                            body = activeEdition.webSocialAdaptation,
                            onCopy = {
                                copyToClipboard(context, "Web & Social Copy", activeEdition.webSocialAdaptation)
                                copiedNotice = "Web & social copy copied"
                            },
                            onShare = {
                                sharePlainText(context, "JustMelDetail Social Post", activeEdition.webSocialAdaptation)
                            }
                        )
                        3 -> FactCheckAndApprovalSection(
                            edition = activeEdition,
                            onToggleOwnerApproval = { approved ->
                                viewModel.updateNewsletterWorkflow(
                                    id = activeEdition.id,
                                    stageIndex = if (approved && activeEdition.workflowStageIndex < 5) 5 else activeEdition.workflowStageIndex,
                                    ownerApproved = approved
                                )
                            }
                        )
                        else -> MeasurementSection(
                            recommendations = activeEdition.measurementRecommendations,
                            selectedGranularity = selectedGranularity,
                            onSelectGranularity = { selectedGranularity = it }
                        )
                    }
                }

                copiedNotice?.let { notice ->
                    item {
                        Text(text = notice, color = AccentEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliverableTextCard(
    title: String,
    body: String,
    isMonospace: Boolean = false,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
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
            Text(text = title, color = AntiqueBrass, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Surface(
                color = ForestBlack,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = body,
                    color = Ivory,
                    fontFamily = if (isMonospace) FontFamily.Monospace else PlusJakartaSansFontFamily,
                    fontSize = if (isMonospace) 11.sp else 13.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    border = BorderStroke(1.dp, AntiqueBrass),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy", color = AntiqueBrass, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onShare,
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = ForestBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share", color = ForestBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FactCheckAndApprovalSection(
    edition: NewsletterEditionEntity,
    onToggleOwnerApproval: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = Charcoal,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Source & Fact-Check Notes",
                    color = WarningAmber,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = edition.sourceFactCheckNotes,
                    color = Ivory,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Surface(
            color = Charcoal,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Privacy Firewall & Owner Approval Checklist",
                    color = AntiqueBrass,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                val items = edition.approvalChecklistJson.split("|").filter { it.isNotBlank() }
                items.forEach { itemText ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(16.dp))
                        Text(text = itemText, color = Linen, fontSize = 12.sp)
                    }
                }

                HorizontalDivider(color = BorderColor)

                Surface(
                    color = ForestBlack,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "FINAL TEST: Would an actual JustMelDetail customer find this useful, relevant, trustworthy and worth reading?",
                        color = Ivory,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onToggleOwnerApproval(!edition.ownerApproved) },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Explicit Owner Approval (Jamel \"Mel\" Tyler)",
                        color = Ivory,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = edition.ownerApproved,
                        onCheckedChange = onToggleOwnerApproval,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ForestBlack,
                            checkedTrackColor = AccentEmerald
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MeasurementSection(
    recommendations: String,
    selectedGranularity: String,
    onSelectGranularity: (String) -> Unit
) {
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
                text = "Performance Measurement & Granularity",
                color = AntiqueBrass,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("TOTAL", "DAY", "HOUR").forEach { gran ->
                    val selected = selectedGranularity == gran
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectGranularity(gran) },
                        color = if (selected) AntiqueBrass else ForestBlack,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (selected) AntiqueBrass else BorderColor)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = gran,
                                color = if (selected) ForestBlack else Ivory,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Honest non-fabricated baseline counters
            Surface(
                color = ForestBlack,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "BASELINE TELEMETRY ($selectedGranularity) — UNVERIFIED / NOT CONNECTED",
                        color = WarningAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Impressions: 0  •  Swipes / Clicks: 0  •  Spend: $0.00",
                        color = Ivory,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Stats refresh approx. every 15 minutes when live ad/email endpoints are linked; values stay 0 rather than fabricated estimates.",
                        color = Linen,
                        fontSize = 11.sp
                    )
                }
            }

            Text(
                text = recommendations,
                color = Linen,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun newsletterFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AntiqueBrass,
    unfocusedBorderColor = BorderColor,
    focusedLabelColor = AntiqueBrass,
    unfocusedLabelColor = Linen,
    focusedTextColor = Ivory,
    unfocusedTextColor = Ivory,
    cursorColor = AntiqueBrass
)
