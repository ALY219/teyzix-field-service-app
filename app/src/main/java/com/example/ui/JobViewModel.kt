package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Job
import com.example.data.repository.JobRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JobViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JobRepository
    
    // UI state flows
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _techEmail = MutableStateFlow("")
    val techEmail: StateFlow<String> = _techEmail.asStateFlow()

    private val _syncStatus = MutableStateFlow("Synced")
    val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = JobRepository(application, database.jobDao())
        
        // Load initial states from repository SharedPreferences
        _isLoggedIn.value = repository.isLoggedIn()
        _techEmail.value = repository.getTechEmail()
        _syncStatus.value = repository.getSyncStatus()

        viewModelScope.launch {
            try {
                repository.preseedIfEmpty()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Connect flow from repository
    val jobs: StateFlow<List<Job>> = repository.allJobs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Calculate live statistics from Jobs list
    val stats: StateFlow<JobStats> = jobs.combine(isLoggedIn) { jobList, _ ->
        val assigned = jobList.filter { it.status == "Assigned" }.size
        val accepted = jobList.filter { it.status == "Accepted" }.size
        val pending = assigned + accepted
        val completed = jobList.filter { it.status == "Completed" }.size
        val rejected = jobList.filter { it.status == "Rejected" }.size
        val total = jobList.size

        JobStats(
            totalAssigned = total,
            pendingJobs = pending,
            completedJobs = completed,
            rejectedJobs = rejected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JobStats()
    )

    // Authentication workflows
    fun handleLogin(email: String, password: String): Boolean {
        _authError.value = null
        if (email.isBlank() || password.isBlank()) {
            _authError.value = "Email and password cannot be empty."
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authError.value = "Please enter a valid email address."
            return false
        }
        if (password.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return false
        }

        return try {
            val success = repository.login(email)
            if (success) {
                _isLoggedIn.value = true
                _techEmail.value = email
                _syncStatus.value = "Synced"
            }
            success
        } catch (e: Exception) {
            _authError.value = "Authentication server failure: ${e.localizedMessage ?: "Unknown error"}"
            false
        }
    }

    fun handleSignup(email: String, password: String): Boolean {
        return handleLogin(email, password) // Simple mirror for signup credentials local database demo
    }

    fun handleLogout() {
        try {
            repository.logout()
            _isLoggedIn.value = false
            _techEmail.value = ""
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Job state transition operations
    fun acceptJob(jobId: String) {
        viewModelScope.launch {
            try {
                repository.updateJobStatus(jobId, "Accepted")
                _syncStatus.value = repository.getSyncStatus()
            } catch (e: Exception) {
                _syncStatus.value = "Error Syncing"
            }
        }
    }

    fun rejectJob(jobId: String) {
        viewModelScope.launch {
            try {
                repository.updateJobStatus(jobId, "Rejected")
                _syncStatus.value = repository.getSyncStatus()
            } catch (e: Exception) {
                _syncStatus.value = "Error Syncing"
            }
        }
    }

    fun submitReport(
        jobId: String,
        coreFindings: String,
        actionsTaken: String,
        additionalRemarks: String,
        imageUri: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                val success = repository.submitServiceReport(
                    jobId,
                    coreFindings,
                    actionsTaken,
                    additionalRemarks,
                    imageUri
                )
                if (success) {
                    _syncStatus.value = repository.getSyncStatus()
                    onSuccess()
                }
            } catch (e: Exception) {
                _syncStatus.value = "Sync Error"
            }
        }
    }

    fun createServiceRequest(
        customerName: String,
        address: String,
        phoneNumber: String,
        scheduledTime: String,
        priority: String,
        issueDescription: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.createNewJob(
                    customerName,
                    address,
                    phoneNumber,
                    scheduledTime,
                    priority,
                    issueDescription
                )
                _syncStatus.value = repository.getSyncStatus()
                onSuccess()
            } catch (e: Exception) {
                _syncStatus.value = "Error Creating Request"
            }
        }
    }
}

data class JobStats(
    val totalAssigned: Int = 0,
    val pendingJobs: Int = 0,
    val completedJobs: Int = 0,
    val rejectedJobs: Int = 0
)
