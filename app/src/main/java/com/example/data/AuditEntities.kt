package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_checks")
data class AuditCheckEntity(
    @PrimaryKey val checkKey: String,
    val optionCode: String,
    val category: String, // "PREREQUISITE" or "NEXT_ACTION"
    val description: String,
    val isChecked: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "post_job_followups")
data class PostJobFollowUpEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val jobTitle: String,
    val watermarkApplied: Boolean = false,
    val scopeAndUtilitiesVerified: Boolean = false,
    val operationalNote: String,
    val reviewReferralDraft: String,
    val promoSeparated: Boolean = true,
    val approvedByOwner: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "newsletter_editions")
data class NewsletterEditionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val editionTitle: String,
    val subjectLine: String,
    val previewText: String,
    val fullCopy: String,
    val emailHtmlLayout: String,
    val webSocialAdaptation: String,
    val sourceFactCheckNotes: String,
    val approvalChecklistJson: String,
    val measurementRecommendations: String,
    val workflowStageIndex: Int = 0, // 0..7 matching RESEARCH -> MEASURE
    val ownerApproved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
