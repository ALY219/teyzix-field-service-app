package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class Job(
    @PrimaryKey val id: String,
    val customerName: String,
    val address: String,
    val phoneNumber: String,
    val scheduledTime: String,
    val priority: String, // "High", "Medium", "Low"
    val issueDescription: String,
    val status: String, // "Assigned", "Accepted", "Rejected", "Completed"
    val coreFindings: String = "",
    val actionsTaken: String = "",
    val additionalRemarks: String = "",
    val imageEvidenceUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
