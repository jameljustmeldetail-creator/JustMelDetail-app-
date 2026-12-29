package com.example.data

import kotlinx.coroutines.flow.Flow

data class ProfileAuditOption(
    val code: String,
    val title: String,
    val resource: String,
    val prerequisites: List<String>,
    val nextActions: List<String>,
    val unverifiedFlags: List<String>,
    val tags: List<String>
)

object AuditCatalog {
    const val WATERMARK_STANDARD = "JustMelDetail • justmeldetail.com • 803-514-4731"

    val options: List<ProfileAuditOption> = listOf(
        ProfileAuditOption(
            code = "1",
            title = "Audit Owned Profiles (GBP, Facebook, Instagram, TikTok)",
            resource = "GBP Manager + Meta/Facebook + Instagram + TikTok Account Settings",
            prerequisites = listOf(
                "Direct access to GBP, Just.Mel.Detail (@Justmeldetailco), Aiken Equestrian Trailer Detailer, @justmeldetail, @jameltyler0641, and TikTok @justmeldetail",
                "Primary contacts confirmed (803-514-4731, jamel@justmeldetail.com, Jamel Tyler)"
            ),
            nextActions = listOf(
                "Verify contact info, hours, service wording, and personal vs. business account separation",
                "Keep feedback/reviews separate from promotional opt-ins"
            ),
            unverifiedFlags = listOf(
                "Live settings, messages, and current bio/listing text on each platform are UNVERIFIED until opened"
            ),
            tags = listOf(
                "GBP Manager",
                "@Justmeldetailco",
                "Aiken Equestrian Trailer Detailer",
                "@justmeldetail",
                "@jameltyler0641",
                "TikTok @justmeldetail"
            )
        ),
        ProfileAuditOption(
            code = "2",
            title = "Audit Third-Party Directories (Booksy, Angi, CanterCrew, etc.)",
            resource = "Directory Search + Claim/Edit Flows + Approved Scope Checklist",
            prerequisites = listOf(
                "Inspection of external listings showing JustMelDetail or Aiken Equestrian Trailer Detailer",
                "Founder approval of current service names, pricing rules, and contact details"
            ),
            nextActions = listOf(
                "Update claimed listings or submit corrections for stale/inaccurate directory entries",
                "Never treat directory views, listings, or estimates as confirmed bookings or profit"
            ),
            unverifiedFlags = listOf(
                "Claim status and live accuracy of third-party directory profiles are UNVERIFIED until checked"
            ),
            tags = listOf("Booksy", "Angi", "CanterCrew", "Scope Checklist")
        ),
        ProfileAuditOption(
            code = "3",
            title = "Draft Post-Job Operational Note & Review/Referral Follow-Up",
            resource = "Watermarked Before/After Photos + Watermark Standard + Approved Message Draft",
            prerequisites = listOf(
                "Job completed and verified with site access, utilities, and approved scope",
                "Watermark applied: 'JustMelDetail • justmeldetail.com • 803-514-4731'"
            ),
            nextActions = listOf(
                "Review and approve factual operational note and review/referral request",
                "Keep feedback separate from promotional opt-ins"
            ),
            unverifiedFlags = listOf(
                "Draft messages and review/referral asks are UNVERIFIED as confirmed bookings or profit"
            ),
            tags = listOf("Watermark Standard", "Operational Note", "Separate Review Ask")
        )
    )

    val workflowStages = listOf(
        "RESEARCH",
        "VERIFY",
        "EDIT",
        "PRIVACY REVIEW",
        "BRAND REVIEW",
        "OWNER APPROVAL",
        "PUBLISH",
        "MEASURE"
    )

    fun defaultYearEndEdition(): NewsletterEditionEntity = NewsletterEditionEntity(
        editionTitle = "Year-End / New Year Edition • Aiken & CSRA",
        subjectLine = "Winter Care for Your Vehicle & Horse Trailer in Aiken — Year-End Edition",
        previewText = "Practical cold-weather paint, aluminum oxidation & stall care tips from JustMelDetail.",
        fullCopy = """
JUSTMELDETAIL — AIKEN, SOUTH CAROLINA
Year-End / New Year Edition • Quiet Luxury, Mobile & Studio Detailing

1. SEASONAL LEAD STORY: PREPARING FOR WINTER ROADS & SHOW SEASON IN THE CSRA
As the calendar turns toward a fresh year in Aiken and across the CSRA, cool mornings, red clay mist, and winter road treatments leave silent buildup on daily drivers, fleet trucks, and horse trailers alike. Taking a measured, preventive approach now preserves clear coat, bright aluminum, and cabin comfort before spring equestrian traffic picks up.

2. PRACTICAL VEHICLE-CARE EDUCATION (AT-HOME TIPS)
• Rinse First, Wash Cool: Never wipe dry dust or red clay directly off paint; rinse thoroughly and work on cool panels in the shade.
• Diluted IPA Wipe-Down Caution: When stripping old wax before applying fresh protection, dilute isopropyl alcohol to a weak 10–13% mix with distilled water (never straight from the bottle), wipe lightly on cool panels, and re-protect the same day.
• Black Textured Trim Care: Apply diluted cleaner to a soft detailing brush rather than spraying onto adjacent paint, lift residue immediately with a dry microfiber towel, and follow with trim dressing.

3. DETAILING SERVICE SPOTLIGHT: COMMERCIAL AUTOMOTIVE FLEET SUBSCRIPTIONS
For Aiken businesses and farm operations running working pickups and service vehicles, predictable upkeep reduces downtime:
• Tier 1 — Basic Fleet Wash & Vacuum ($65–$95 / vehicle / month, bi-weekly): Exterior foam wash, streak-free glass, wheel/tire degreasing, cab wipe-down, and vacuuming.
• Tier 2 — Full Maintenance Retainer ($120–$180 / vehicle / month): Bi-weekly wash plus monthly interior steam sanitization, leather conditioning, vinyl UV barrier, and paint sealant refresh with priority off-hours/weekend scheduling.

4. EQUESTRIAN TRAILER & HEAVY RIG CARE
Heading between Aiken barns and regional showgrounds? Aluminum oxidation, road tar, and rubber stall mats need tailored care:
• Wash & Protect: $15–$22 / linear foot
• Decontamination & Acid Wash / Polish: $25–$35+ / linear foot
• Stall Sanitize & Mat Power-Wash: $120–$200 flat fee / trailer
• Living Quarters Deep Clean: $150–$350 flat fee
• Show-Ready Monthly Subscription: $175–$325 / month per rig (dually truck + horse trailer)
Note: Mobile dispatches require verified on-site water and power access, and services are confirmed after scope check.

5. AIKEN COMMUNITY & CORRIDOR NOTE
Serving South Boundary, Silver Bluff Road, and surrounding CSRA equestrian corridors with quiet, dependable craftsmanship—built around your barn schedule and fleet operations.

6. THANK YOU FROM JAMEL "MEL" TYLER
Thank you to every Aiken driver, barn manager, and fleet operator who trusted JustMelDetail this year. Your vehicles and rigs represent hard work—we are proud to help keep them road- and show-ready into the new year.

7. SCHEDULE IN UNDER 60 SECONDS
Ready for a winter reset or 2027 fleet/trailer retainer?
• Studio Base: 743 Silver Bluff Rd, Aiken, SC 29803
• Hours: Mon–Sat, 9:00 AM – 6:00 PM (confirm holiday hours prior to dispatch)
• Call / Text: (803) 514-4731
• Email: jamel@justmeldetail.com
• Web: justmeldetail.com
• Social: @justmeldetail (Instagram/TikTok) • Just.Mel.Detail (@Justmeldetailco)
        """.trimIndent(),
        emailHtmlLayout = """
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>JustMelDetail Year-End Edition</title></head>
<body style="margin:0;padding:0;background-color:#101A16;color:#F1E9D8;font-family:Georgia,serif;">
  <table width="100%" cellpadding="0" cellspacing="0" style="background-color:#101A16;padding:24px 12px;">
    <tr><td align="center">
      <table width="600" cellpadding="0" cellspacing="0" style="background-color:#272C28;border:1px solid #B69658;border-radius:12px;overflow:hidden;">
        <tr>
          <td style="background-color:#101A16;padding:28px 32px;border-bottom:2px solid #B69658;text-align:center;">
            <div style="color:#B69658;font-size:11px;letter-spacing:2px;text-transform:uppercase;font-family:Arial,sans-serif;">AIKEN, SOUTH CAROLINA • CSRA</div>
            <h1 style="margin:8px 0 4px;color:#F1E9D8;font-size:28px;font-weight:bold;">JustMelDetail</h1>
            <div style="color:#D8CCB3;font-size:13px;font-family:Arial,sans-serif;">Year-End / New Year Customer Edition</div>
          </td>
        </tr>
        <tr>
          <td style="padding:28px 32px;color:#F1E9D8;font-family:Arial,sans-serif;font-size:14px;line-height:1.65;">
            <h2 style="color:#B69658;font-family:Georgia,serif;font-size:20px;margin-top:0;">Winter Paint &amp; Horse Trailer Readiness</h2>
            <p style="color:#D8CCB3;">Cooler mornings and CSRA clay roads call for gentle wash prep, safe 10–13% IPA wax-strip practices when refreshing sealants, and thorough stall mat sanitization before spring show schedules begin.</p>
            <div style="background-color:#101A16;border-left:3px solid #B69658;padding:16px;margin:20px 0;">
              <strong style="color:#B69658;">Service Rate Reference (Verified Schedule A)</strong><br/>
              <span style="color:#F1E9D8;">• Fleet Tier 1 &amp; 2: $65–$180 / vehicle / month</span><br/>
              <span style="color:#F1E9D8;">• Trailer Wash &amp; Protect: $15–$22 / linear ft</span><br/>
              <span style="color:#F1E9D8;">• Stall Sanitize &amp; Mat Wash: $120–$200 flat fee</span>
            </div>
            <p style="color:#D8CCB3;">Thank you for supporting independent detailing craftsmanship in Aiken, SC.</p>
            <div style="text-align:center;margin:24px 0 8px;">
              <a href="https://justmeldetail.com" style="display:inline-block;background-color:#B69658;color:#101A16;text-decoration:none;font-weight:bold;padding:12px 26px;border-radius:8px;">Book at justmeldetail.com</a>
            </div>
          </td>
        </tr>
        <tr>
          <td style="background-color:#101A16;padding:18px 32px;text-align:center;color:#D8CCB3;font-family:Arial,sans-serif;font-size:11px;border-top:1px solid #B69658;">
            JustMelDetail • 743 Silver Bluff Rd, Aiken, SC 29803 • (803) 514-4731 • jamel@justmeldetail.com
          </td>
        </tr>
      </table>
    </td></tr>
  </table>
</body>
</html>
        """.trimIndent(),
        webSocialAdaptation = """
WEBSITE / GBP / SOCIAL ADAPTATION (UNVERIFIED UNTIL OWNER APPROVAL)

[Instagram / Facebook Caption]
Closing out the year in Aiken with clean paint, protected trim, and show-ready trailers.
Winter clay and road film take a toll on daily drivers and horse rigs alike. Remember: always wash cool panels first, keep any IPA prep diluted (10–13%), and re-seal paint the same day.
Need mobile fleet or equestrian trailer service across Aiken & the CSRA?
743 Silver Bluff Rd, Aiken, SC 29803 | (803) 514-4731 | justmeldetail.com

[Short-Form Video Hook — TikTok @justmeldetail]
"Aiken horse trailer & truck owners: before you book a spring wash, check these 3 spots for aluminum oxidation and mat buildup."
        """.trimIndent(),
        sourceFactCheckNotes = """
SOURCE & FACT-CHECK NOTES:
• Verified Business Base: 743 Silver Bluff Rd, Aiken, SC 29803 | Founder: Jamel "Mel" Tyler | (803) 514-4731 | jamel@justmeldetail.com | justmeldetail.com.
• Verified Pricing: Schedule A Service Card (Tier 1 $65–$95/mo, Tier 2 $120–$180/mo, Trailer Wash $15–$22/ft, Acid Wash $25–$35+/ft, Stall Sanitize $120–$200, Living Quarters $150–$350, Show-Ready Monthly $175–$325/mo).
• Verified Education: Keepable Guide (IPA Wax Removal 10–13% dilution, wipe on/off on cool shaded panels).
• FLAGGED AS MISSING / UNVERIFIED:
  1. Specific New Year's Eve / New Year's Day holiday operating hours are UNVERIFIED — confirm before sending.
  2. Live social handle consistency across @Justmeldetailco, @justmeldetail, and directory listings (Booksy/Angi/CanterCrew) is UNVERIFIED until audited.
  3. Zero testimonials, customer names, discounts, or unverified completed jobs were included.
        """.trimIndent(),
        approvalChecklistJson = "No private calendar, email, bank, or billing data|No invented reviews, discounts, or unverified jobs|Contact details verified: (803) 514-4731 & 743 Silver Bluff Rd|Holiday schedule confirmed by Jamel Tyler|Owner sign-off granted before publishing or emailing",
        measurementRecommendations = """
MEASUREMENT & TRACKING PLAN (NON-FABRICATED BASELINE)
• Granularity Tracking: Track campaign/ad delivery across TOTAL, DAY, and HOUR windows (avoiding assuming impressions or clicks equal confirmed bookings or profit).
• Primary Customer Metrics:
  1. Direct booking inquiries (justmeldetail.com clicks & calls/texts to 803-514-4731).
  2. Email open rate & opt-out compliance (keeping feedback separate from promotional opt-ins).
  3. Confirmed appointments logged in Room Vault & actual completed invoices.
• Reminder: Directory views, GBP impressions, and draft messages are UNVERIFIED as confirmed bookings or profit until settled.
        """.trimIndent(),
        workflowStageIndex = 2, // EDIT stage ready for Privacy/Brand/Owner Review
        ownerApproved = false
    )
}

class AuditAndNewsletterRepository(private val dao: AuditDao) {
    val auditChecks: Flow<List<AuditCheckEntity>> = dao.observeAuditChecks()
    val followUps: Flow<List<PostJobFollowUpEntity>> = dao.observePostJobFollowUps()
    val newsletterEditions: Flow<List<NewsletterEditionEntity>> = dao.observeNewsletterEditions()

    suspend fun ensureSeeded() {
        val checkEntities = AuditCatalog.options.flatMap { opt ->
            val prereqs = opt.prerequisites.mapIndexed { idx, text ->
                AuditCheckEntity(
                    checkKey = "${opt.code}_PREREQ_$idx",
                    optionCode = opt.code,
                    category = "PREREQUISITE",
                    description = text,
                    isChecked = false
                )
            }
            val actions = opt.nextActions.mapIndexed { idx, text ->
                AuditCheckEntity(
                    checkKey = "${opt.code}_ACTION_$idx",
                    optionCode = opt.code,
                    category = "NEXT_ACTION",
                    description = text,
                    isChecked = false
                )
            }
            prereqs + actions
        }
        dao.insertChecksIfAbsent(checkEntities)
    }

    suspend fun ensureNewsletterSeeded(existingCount: Int) {
        if (existingCount == 0) {
            dao.insertNewsletterEdition(AuditCatalog.defaultYearEndEdition())
        }
    }

    suspend fun toggleCheck(checkKey: String, checked: Boolean) {
        dao.updateCheckStatus(checkKey, checked)
    }

    suspend fun savePostJobFollowUp(followUp: PostJobFollowUpEntity) {
        dao.insertPostJobFollowUp(followUp)
    }

    suspend fun deletePostJobFollowUp(id: Long) {
        dao.deletePostJobFollowUp(id)
    }

    suspend fun saveNewsletterEdition(edition: NewsletterEditionEntity): Long {
        return dao.insertNewsletterEdition(edition)
    }

    suspend fun updateNewsletterWorkflow(id: Long, stageIndex: Int, ownerApproved: Boolean) {
        dao.updateNewsletterWorkflow(id, stageIndex, ownerApproved)
    }
}
