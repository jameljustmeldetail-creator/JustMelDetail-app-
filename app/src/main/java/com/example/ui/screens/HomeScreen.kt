package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToServices: () -> Unit,
    onNavigateToBooking: () -> Unit,
    onNavigateToAiHost: () -> Unit,
    onNavigateToVault: () -> Unit,
    onNavigateToAudit: () -> Unit = {},
    onNavigateToNewsletter: () -> Unit = {},
    onNavigateToRigSafety: () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DarkSurfaceVariant, DarkSurface)
                        )
                    )
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryGold.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "AIKEN, SC • 743 SILVER BLUFF RD",
                                color = PrimaryGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(14.dp))
                            Text(text = "(803) 514-4731", color = PrimaryCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        text = "JustMelDetail",
                        color = TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "Elite Automotive Fleet Subscriptions & Equestrian Trailer Detailing. Mobile & Studio Service across Aiken County and Tryon Equestrian Corridors.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onNavigateToBooking,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = DarkBackground, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Book in 60s", color = DarkBackground, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onNavigateToAiHost,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryCyan),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Voice Host", color = PrimaryCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Stats / Features Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Fleet Retainers",
                    subtitle = "$65 - $180 / mo",
                    icon = Icons.Default.DirectionsCar,
                    color = PrimaryCyan,
                    onClick = onNavigateToServices
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Equestrian Rigs",
                    subtitle = "$15 - $35 / ft",
                    icon = Icons.Default.LocalShipping,
                    color = PrimaryGold,
                    onClick = onNavigateToServices
                )
            }
        }

        // Feature Navigation Cards
        item {
            Text(
                text = "Core Services & Portal",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        item {
            MenuNavigationCard(
                title = "Interactive Service Pricing Cards",
                description = "View Tier 1 & Tier 2 Fleet Wash packages and Trailer Acid Wash / Stall Sanitization.",
                icon = Icons.Default.ListAlt,
                badge = "View Cards",
                onClick = onNavigateToServices
            )
        }

        item {
            MenuNavigationCard(
                title = "60-Second Instant Booking & Payment",
                description = "Choose your service, vehicle/trailer count, dispatch location, and secure instant confirmation.",
                icon = Icons.Default.EventAvailable,
                badge = "Book Fast",
                onClick = onNavigateToBooking
            )
        }

        item {
            MenuNavigationCard(
                title = "AI Voice Assistant & Detailing Host",
                description = "Talk to Mel's AI host via voice recognition or text to ask questions about Aiken services & IPA wax removal.",
                icon = Icons.Default.SupportAgent,
                badge = "Live AI",
                onClick = onNavigateToAiHost
            )
        }

        item {
            MenuNavigationCard(
                title = "My Bookings Vault (Room Local DB)",
                description = "Review your saved active fleet service schedules, Net-30 invoices, and appointment history.",
                icon = Icons.Default.FolderShared,
                badge = "Offline Vault",
                tag = "nav_vault_card",
                onClick = onNavigateToVault
            )
        }

        item {
            Text(
                text = "Owner Operations & Equestrian Safety",
                color = PrimaryGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }

        item {
            MenuNavigationCard(
                title = "Profile & Directory Audit Menu",
                description = "Run GBP, Meta, TikTok, Booksy & CanterCrew audits or draft watermarked post-job review follow-ups.",
                icon = Icons.Default.FactCheck,
                badge = "Audit 1-3",
                tag = "nav_audit_card",
                onClick = onNavigateToAudit
            )
        }

        item {
            MenuNavigationCard(
                title = "Customer Newsletter Engine",
                description = "Year-End / New Year Quiet Luxury edition, privacy firewall QC, approval checklist & telemetry baseline.",
                icon = Icons.Default.Newspaper,
                badge = "Year-End",
                tag = "nav_newsletter_card",
                onClick = onNavigateToNewsletter
            )
        }

        item {
            MenuNavigationCard(
                title = "Rig Physics & Aiken Zone Router",
                description = "Combined dually + horse trailer stopping estimator, Aiken Geohash-6 corridors & fail-closed safety gate.",
                icon = Icons.Default.VerifiedUser,
                badge = "Safety Gate",
                tag = "nav_rig_safety_card",
                onClick = onNavigateToRigSafety
            )
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun MenuNavigationCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badge: String,
    tag: String = "",
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PrimaryGold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryGold, modifier = Modifier.size(24.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PrimaryCyan.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = badge,
                            color = PrimaryCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(text = description, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
    }
}
