package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditDao {
    @Query("SELECT * FROM audit_checks ORDER BY optionCode ASC, category DESC")
    fun observeAuditChecks(): Flow<List<AuditCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChecksIfAbsent(checks: List<AuditCheckEntity>)

    @Query("UPDATE audit_checks SET isChecked = :checked, updatedAt = :updatedAt WHERE checkKey = :checkKey")
    suspend fun updateCheckStatus(checkKey: String, checked: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM post_job_followups ORDER BY createdAt DESC")
    fun observePostJobFollowUps(): Flow<List<PostJobFollowUpEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostJobFollowUp(followUp: PostJobFollowUpEntity): Long

    @Query("DELETE FROM post_job_followups WHERE id = :id")
    suspend fun deletePostJobFollowUp(id: Long)

    @Query("SELECT * FROM newsletter_editions ORDER BY createdAt DESC")
    fun observeNewsletterEditions(): Flow<List<NewsletterEditionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsletterEdition(edition: NewsletterEditionEntity): Long

    @Query("UPDATE newsletter_editions SET workflowStageIndex = :stageIndex, ownerApproved = :ownerApproved WHERE id = :id")
    suspend fun updateNewsletterWorkflow(id: Long, stageIndex: Int, ownerApproved: Boolean)
}
