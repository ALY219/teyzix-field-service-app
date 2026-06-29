package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.JobDao
import com.example.data.model.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class JobRepository(
    private val context: Context,
    private val jobDao: JobDao
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("finpulse_auth_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LOGGED_IN = "is_logged_in"
        private const val KEY_TECH_EMAIL = "tech_email"
        private const val KEY_SYNC_STATUS = "sync_status"
    }

    val allJobs: Flow<List<Job>> = jobDao.getAllJobsFlow()

    init {
        // Initialize with realistic mock jobs on first run if database is empty
    }

    suspend fun preseedIfEmpty() {
        val currentJobs = jobDao.getAllJobsFlow().first()
        if (currentJobs.isEmpty()) {
            val mockJobs = listOf(
                Job(
                    id = "job_101",
                    customerName = "Acme Industrial Labs",
                    address = "450 Science Park Rd, Suite B",
                    phoneNumber = "+1 (555) 234-9876",
                    scheduledTime = "Today, 14:00",
                    priority = "High",
                    issueDescription = "Primary HVAC air compressor unit shutting down with high temperature fault. Critical cooling for research cleanroom is failing.",
                    status = "Assigned",
                    timestamp = System.currentTimeMillis() + 1000
                ),
                Job(
                    id = "job_102",
                    customerName = "Zenith Corp Headquarters",
                    address = "1200 Enterprise Pkwy, Bldg 4",
                    phoneNumber = "+1 (555) 876-5432",
                    scheduledTime = "Today, 16:30",
                    priority = "Medium",
                    issueDescription = "Sub-level server rack cooling fan speed calibration required. Warning alarms triggered on row G.",
                    status = "Assigned",
                    timestamp = System.currentTimeMillis() + 2000
                ),
                Job(
                    id = "job_103",
                    customerName = "Apex Global Logistics",
                    address = "89 Dockside Way, Terminal 3",
                    phoneNumber = "+1 (555) 345-6789",
                    scheduledTime = "Tomorrow, 09:00",
                    priority = "High",
                    issueDescription = "Hydraulic pressure loss on automated truck leveling dock 14. Severe loading delays on site.",
                    status = "Accepted",
                    timestamp = System.currentTimeMillis() + 3000
                ),
                Job(
                    id = "job_104",
                    customerName = "Helix Pharma Solutions",
                    address = "710 Gene Tech Lane, Room 405",
                    phoneNumber = "+1 (555) 456-7890",
                    scheduledTime = "Tomorrow, 13:15",
                    priority = "Low",
                    issueDescription = "Semi-annual calibration check of high-efficiency particulate air (HEPA) filters in biosafety cabinet.",
                    status = "Assigned",
                    timestamp = System.currentTimeMillis() + 4000
                ),
                Job(
                    id = "job_105",
                    customerName = "Sovereign Retail Center",
                    address = "909 Galleria Blvd, Suite 10",
                    phoneNumber = "+1 (555) 901-2345",
                    scheduledTime = "July 1, 11:00",
                    priority = "Medium",
                    issueDescription = "Point-of-sale thermal printers failing to sync with central ledger server. Multiple customer terminals disrupted.",
                    status = "Completed",
                    coreFindings = "Discovered physical damage in main Cat6 interface cable connecting the central switch.",
                    actionsTaken = "Replaced damaged Cat6 patch cable. Terminated and certified endpoints. Re-established connectivity with central ledger server.",
                    additionalRemarks = "All terminals successfully tested and synchronized.",
                    timestamp = System.currentTimeMillis() - 100000
                )
            )
            jobDao.insertJobs(mockJobs)
        }
    }

    // Secure auth simulation mirroring secure-store
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_LOGGED_IN, false)
    }

    fun getTechEmail(): String {
        return prefs.getString(KEY_TECH_EMAIL, "technician@finpulse.com") ?: "technician@finpulse.com"
    }

    fun getSyncStatus(): String {
        return prefs.getString(KEY_SYNC_STATUS, "Synced") ?: "Synced"
    }

    fun login(email: String): Boolean {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_TECH_EMAIL, email)
            .putString(KEY_SYNC_STATUS, "Synced")
            .apply()
        return true
    }

    fun logout() {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .remove(KEY_TECH_EMAIL)
            .apply()
    }

    // Database Actions
    suspend fun updateJobStatus(id: String, newStatus: String) {
        val existingJob = jobDao.getJobById(id)
        if (existingJob != null) {
            val updated = existingJob.copy(
                status = newStatus,
                timestamp = System.currentTimeMillis()
            )
            jobDao.updateJob(updated)
            setSyncing()
        }
    }

    suspend fun submitServiceReport(
        id: String,
        coreFindings: String,
        actionsTaken: String,
        additionalRemarks: String,
        imageUri: String?
    ): Boolean {
        val existingJob = jobDao.getJobById(id) ?: return false
        val updated = existingJob.copy(
            status = "Completed",
            coreFindings = coreFindings,
            actionsTaken = actionsTaken,
            additionalRemarks = additionalRemarks,
            imageEvidenceUri = imageUri,
            timestamp = System.currentTimeMillis()
        )
        jobDao.updateJob(updated)
        setSyncing()
        return true
    }

    private fun setSyncing() {
        prefs.edit().putString(KEY_SYNC_STATUS, "Syncing...").apply()
        // Simulate network synchronization background thread completion
        prefs.edit().putString(KEY_SYNC_STATUS, "Synced").apply()
    }

    suspend fun createNewJob(
        customerName: String,
        address: String,
        phoneNumber: String,
        scheduledTime: String,
        priority: String,
        issueDescription: String
    ) {
        val newJob = Job(
            id = "job_" + UUID.randomUUID().toString().take(6),
            customerName = customerName,
            address = address,
            phoneNumber = phoneNumber,
            scheduledTime = scheduledTime,
            priority = priority,
            issueDescription = issueDescription,
            status = "Assigned",
            timestamp = System.currentTimeMillis()
        )
        jobDao.insertJob(newJob)
    }
}
