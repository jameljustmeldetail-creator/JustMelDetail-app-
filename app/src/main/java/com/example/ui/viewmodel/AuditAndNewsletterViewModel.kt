package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AuditAndNewsletterRepository
import com.example.data.AuditCatalog
import com.example.data.AuditCheckEntity
import com.example.data.NewsletterEditionEntity
import com.example.data.PostJobFollowUpEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AuditNewsletterVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

sealed interface DraftUiState {
    data object Idle : DraftUiState
    data object Loading : DraftUiState
    data class Success(val message: String) : DraftUiState
    data class Error(val message: String) : DraftUiState
}

class AuditAndNewsletterViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AuditAndNewsletterRepository

    val auditChecks: StateFlow<List<AuditCheckEntity>>
    val followUps: StateFlow<List<PostJobFollowUpEntity>>
    val newsletterEditions: StateFlow<List<NewsletterEditionEntity>>

    private val _followUpDraftState = MutableStateFlow<DraftUiState>(DraftUiState.Idle)
    val followUpDraftState: StateFlow<DraftUiState> = _followUpDraftState.asStateFlow()

    private val _newsletterDraftState = MutableStateFlow<DraftUiState>(DraftUiState.Idle)
    val newsletterDraftState: StateFlow<DraftUiState> = _newsletterDraftState.asStateFlow()

    private val _generatedFollowUpNote = MutableStateFlow<Pair<String, String>?>(null)
    val generatedFollowUpNote: StateFlow<Pair<String, String>?> = _generatedFollowUpNote.asStateFlow()

    private val followUpSchema = Schema.obj(
        properties = mapOf(
            "operationalNote" to Schema.string(
                description = "Factual post-job operational note verifying scope, site access, utilities, and surface condition without inventing claims."
            ),
            "reviewReferralDraft" to Schema.string(
                description = "Separate polite review and referral request referencing watermarked photos, completely separate from promotional opt-ins."
            )
        )
    )

    private val newsletterSchema = Schema.obj(
        properties = mapOf(
            "editionTitle" to Schema.string(description = "Edition name and season"),
            "subjectLine" to Schema.string(description = "Email subject line"),
            "previewText" to Schema.string(description = "Inbox preview text"),
            "fullCopy" to Schema.string(description = "9-part structured customer newsletter copy"),
            "emailHtmlLayout" to Schema.string(description = "Email-ready HTML layout using #101A16, #B69658, #F1E9D8, #272C28, #D8CCB3"),
            "webSocialAdaptation" to Schema.string(description = "Website, GBP, Instagram/Facebook, and TikTok copy"),
            "sourceFactCheckNotes" to Schema.string(description = "Source verification and explicit flags for any unverified or missing facts"),
            "approvalChecklist" to Schema.string(description = "Pipe-delimited approval checklist items"),
            "measurementRecommendations" to Schema.string(description = "Performance measurement plan across TOTAL, DAY, HOUR windows")
        )
    )

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryFollowUpModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW, followUpSchema, 4096)
    }

    private val fallbackFollowUpModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, followUpSchema, 4096)
    }

    private val primaryNewsletterModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW, newsletterSchema, 8192)
    }

    private val fallbackNewsletterModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, newsletterSchema, 8192)
    }

    init {
        val dao = AppDatabase.getDatabase(application).auditDao()
        repository = AuditAndNewsletterRepository(dao)

        auditChecks = repository.auditChecks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        followUps = repository.followUps.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        newsletterEditions = repository.newsletterEditions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            repository.ensureSeeded()
            val existing = repository.newsletterEditions.first()
            repository.ensureNewsletterSeeded(existing.size)
        }
    }

    fun toggleAuditCheck(checkKey: String, isChecked: Boolean) {
        viewModelScope.launch {
            repository.toggleCheck(checkKey, isChecked)
        }
    }

    fun saveFollowUp(
        jobTitle: String,
        watermarkApplied: Boolean,
        scopeVerified: Boolean,
        operationalNote: String,
        reviewDraft: String,
        promoSeparated: Boolean,
        approvedByOwner: Boolean
    ) {
        viewModelScope.launch {
            repository.savePostJobFollowUp(
                PostJobFollowUpEntity(
                    jobTitle = jobTitle.ifBlank { "Completed Aiken Detail Job" },
                    watermarkApplied = watermarkApplied,
                    scopeAndUtilitiesVerified = scopeVerified,
                    operationalNote = operationalNote,
                    reviewReferralDraft = reviewDraft,
                    promoSeparated = promoSeparated,
                    approvedByOwner = approvedByOwner
                )
            )
            _followUpDraftState.value = DraftUiState.Success("Saved to Room Audit Vault")
        }
    }

    fun deleteFollowUp(id: Long) {
        viewModelScope.launch {
            repository.deletePostJobFollowUp(id)
        }
    }

    fun updateNewsletterWorkflow(id: Long, stageIndex: Int, ownerApproved: Boolean) {
        viewModelScope.launch {
            repository.updateNewsletterWorkflow(id, stageIndex, ownerApproved)
        }
    }

    fun draftFollowUpWithAi(jobTitle: String, scopeSummary: String) {
        if (jobTitle.isBlank() && scopeSummary.isBlank()) {
            _followUpDraftState.value = DraftUiState.Error("Enter a job title or verified scope summary first.")
            return
        }
        viewModelScope.launch {
            _followUpDraftState.value = DraftUiState.Loading
            try {
                val prompt = """
                    You are drafting Option 3 of the JustMelDetail Profile & Directory Audit Menu for Aiken, SC.
                    Business: JustMelDetail | 743 Silver Bluff Rd, Aiken, SC 29803 | (803) 514-4731 | justmeldetail.com | jamel@justmeldetail.com
                    Watermark standard: ${AuditCatalog.WATERMARK_STANDARD}
                    Job title: $jobTitle
                    Verified scope & notes: $scopeSummary

                    Rules:
                    - Keep the operationalNote strictly factual (utilities, access, scope completed, surface care observations). Never invent reviews, testimonials, discounts, or metrics.
                    - Keep the reviewReferralDraft polite and completely separate from any promotional opt-ins or marketing offers.
                """.trimIndent()

                val jsonText = runWithFallback(primaryFollowUpModel, fallbackFollowUpModel) { model ->
                    val sb = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        sb.append(chunk.text.orEmpty())
                    }
                    sb.toString()
                }
                if (jsonText.isBlank()) {
                    _followUpDraftState.value = DraftUiState.Error("AI returned an empty response.")
                    return@launch
                }
                val json = JSONObject(jsonText)
                val opNote = json.getString("operationalNote")
                val revDraft = json.getString("reviewReferralDraft")
                _generatedFollowUpNote.value = opNote to revDraft
                _followUpDraftState.value = DraftUiState.Success("AI draft ready for owner review.")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Follow-up AI draft timed out", e)
                _followUpDraftState.value = DraftUiState.Error("AI draft timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Follow-up AI draft failed", e)
                _followUpDraftState.value = DraftUiState.Error(e.localizedMessage ?: "Failed to draft follow-up.")
            }
        }
    }

    fun clearGeneratedFollowUp() {
        _generatedFollowUpNote.value = null
    }

    fun generateNewsletterEdition(editionTopic: String, verifiedFocusNotes: String) {
        if (editionTopic.isBlank()) {
            _newsletterDraftState.value = DraftUiState.Error("Enter an edition name or seasonal theme first.")
            return
        }
        viewModelScope.launch {
            _newsletterDraftState.value = DraftUiState.Loading
            try {
                val prompt = """
                    Act as editorial director, customer communications strategist, and quality-control reviewer for JustMelDetail in Aiken, South Carolina (CSRA).
                    Edition requested: $editionTopic
                    Verified seasonal/service focus notes: ${verifiedFocusNotes.ifBlank { "Winter & New Year automotive and equestrian trailer preservation in Aiken, SC" }}

                    Verified Business Facts:
                    - Studio Base: 743 Silver Bluff Rd, Aiken, SC 29803
                    - Founder: Jamel "Mel" Tyler
                    - Phone/Text: (803) 514-4731 | Email: jamel@justmeldetail.com | Web: justmeldetail.com
                    - Social: @justmeldetail (Instagram/TikTok), Just.Mel.Detail (@Justmeldetailco), Aiken Equestrian Trailer Detailer
                    - Automotive Fleet Subscriptions: Tier 1 Basic Fleet Wash & Vacuum ($65-$95/vehicle/mo bi-weekly), Tier 2 Full Maintenance Retainer ($120-$180/vehicle/mo).
                    - Equestrian Trailer Services: Wash & Protect ($15-$22/ft), Decontamination & Acid Wash ($25-$35+/ft), Stall Sanitize & Mat Power-Wash ($120-$200), Living Quarters Deep Clean ($150-$350), Show-Ready Monthly ($175-$325/mo).
                    - Education: 10-13% diluted IPA wipe-down on cool shaded panels, rinse clay/dust first, re-protect same day.

                    Brand Direction & Palette:
                    Quiet luxury, Aiken heritage, equestrian influence, approachable expertise.
                    Palette: Forest Black #101A16, Antique Brass #B69658, Ivory #F1E9D8, Charcoal #272C28, Linen #D8CCB3.

                    STRICT PRIVACY FIREWALL & ACCURACY RULES:
                    - NEVER invent reviews, testimonials, customer names, discounts, promos, or completed jobs.
                    - NEVER include personal calendars, private emails, bank/payment failures, or subscription billing notices.
                    - Flag any missing time-sensitive details (like holiday hours) as UNVERIFIED in sourceFactCheckNotes.
                    - Include all 9 editorial sections in fullCopy.
                    - Include pipe-delimited checklist items in approvalChecklist.
                    - Include TOTAL/DAY/HOUR tracking guidance in measurementRecommendations without fabricating performance numbers.
                """.trimIndent()

                val jsonText = runWithFallback(primaryNewsletterModel, fallbackNewsletterModel) { model ->
                    val sb = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        sb.append(chunk.text.orEmpty())
                    }
                    sb.toString()
                }
                if (jsonText.isBlank()) {
                    _newsletterDraftState.value = DraftUiState.Error("AI returned an empty newsletter.")
                    return@launch
                }

                val json = JSONObject(jsonText)
                val edition = NewsletterEditionEntity(
                    editionTitle = json.getString("editionTitle"),
                    subjectLine = json.getString("subjectLine"),
                    previewText = json.getString("previewText"),
                    fullCopy = json.getString("fullCopy"),
                    emailHtmlLayout = json.getString("emailHtmlLayout"),
                    webSocialAdaptation = json.getString("webSocialAdaptation"),
                    sourceFactCheckNotes = json.getString("sourceFactCheckNotes"),
                    approvalChecklistJson = json.getString("approvalChecklist"),
                    measurementRecommendations = json.getString("measurementRecommendations"),
                    workflowStageIndex = 2, // Starts at EDIT for Privacy, Brand, and Owner Approval
                    ownerApproved = false
                )
                repository.saveNewsletterEdition(edition)
                _newsletterDraftState.value = DraftUiState.Success("New edition drafted! Review Privacy & Owner Approval before publishing.")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Newsletter generation timed out", e)
                _newsletterDraftState.value = DraftUiState.Error("Newsletter generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Newsletter generation failed", e)
                _newsletterDraftState.value = DraftUiState.Error(e.localizedMessage ?: "Failed to generate newsletter.")
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }
}
