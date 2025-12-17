package com.example.modelingagency.portfolio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.data.model.PortfolioItem
import com.example.modelingagency.data.repository.PortfolioRepository
import kotlinx.coroutines.launch

class PortfolioViewModel : ViewModel() {

    private val portfolioRepository = PortfolioRepository()
    private val userRepository = com.example.modelingagency.data.repository.UserRepository()

    private val _portfolioItems = MutableLiveData<List<PortfolioItem>>()
    val portfolioItems: LiveData<List<PortfolioItem>> = _portfolioItems

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun loadPortfolio() {
        val authToken = ApiClient.getAuthToken()
        val userId = ApiClient.getUserId()

        if (authToken != null && userId != null) {
            _isLoading.value = true
            viewModelScope.launch {
                val result = portfolioRepository.getUserPortfolio(userId)
                _isLoading.value = false
                result.fold(
                    onSuccess = { items ->
                        _portfolioItems.value = items
                    },
                    onFailure = { exception ->
                        _errorMessage.value = exception.message ?: "Failed to load portfolio"
                    }
                )
            }
        } else {
            _errorMessage.value = "No user logged in"
        }
    }

    fun addPortfolioItem(portfolioItem: PortfolioItem) {
        val userId = ApiClient.getUserId()
        android.util.Log.d("PortfolioViewModel", "addPortfolioItem called. UserId: $userId")
        if (userId != null) {
            viewModelScope.launch {
                android.util.Log.d("PortfolioViewModel", "Starting upload for portfolio item")
                val result = portfolioRepository.uploadPortfolioItem(userId, portfolioItem)
                result.fold(
                    onSuccess = {
                        android.util.Log.d("PortfolioViewModel", "Upload successful, refreshing portfolio")
                        loadPortfolio() // Refresh the list
                    },
                    onFailure = { exception ->
                        android.util.Log.e("PortfolioViewModel", "Upload failed: ${exception.message}")
                        _errorMessage.value = exception.message ?: "Failed to add portfolio item"
                    }
                )
            }
        } else {
            android.util.Log.e("PortfolioViewModel", "Cannot upload - user ID is null")
            _errorMessage.value = "User not logged in"
        }
    }

    fun deletePortfolioItem(itemId: String) {
        val userId = ApiClient.getUserId()
        if (userId != null) {
            viewModelScope.launch {
                val result = portfolioRepository.deletePortfolioItem(userId, itemId)
                result.fold(
                    onSuccess = {
                        loadPortfolio() // Refresh the list
                    },
                    onFailure = { exception ->
                        _errorMessage.value = exception.message ?: "Failed to delete portfolio item"
                    }
                )
            }
        }
    }

    fun updatePortfolioItem(itemId: String, portfolioItem: PortfolioItem) {
        val userId = ApiClient.getUserId()
        if (userId != null) {
            viewModelScope.launch {
                val result = portfolioRepository.updatePortfolioItem(userId, itemId, portfolioItem)
                result.fold(
                    onSuccess = {
                        loadPortfolio() // Refresh the list
                    },
                    onFailure = { exception ->
                        _errorMessage.value = exception.message ?: "Failed to update portfolio item"
                    }
                )
            }
        }
    }
    
    fun getCurrentUser(callback: (com.example.modelingagency.data.model.User?) -> Unit) {
        val userId = ApiClient.getUserId()
        if (userId != null) {
            viewModelScope.launch {
                val result = userRepository.getUserById(userId)
                result.fold(
                    onSuccess = { user ->
                        callback(user)
                    },
                    onFailure = {
                        callback(null)
                    }
                )
            }
        } else {
            callback(null)
        }
    }
    
    fun updateProfileDetails(
        measurements: com.example.modelingagency.data.model.Measurements,
        height: String,
        hairColor: String,
        eyeColor: String,
        socialMedia: com.example.modelingagency.data.model.SocialMedia
    ) {
        val userId = ApiClient.getUserId()
        if (userId != null) {
            viewModelScope.launch {
                // Get current user data first
                val userResult = userRepository.getUserById(userId)
                userResult.fold(
                    onSuccess = { currentUser ->
                        // Update user with new measurements and social media
                        val updatedUser = currentUser.copy(
                            measurements = measurements,
                            height = height,
                            hairColor = hairColor,
                            eyeColor = eyeColor,
                            socialMedia = socialMedia
                        )
                        
                        val updateResult = userRepository.updateUser(userId, updatedUser)
                        updateResult.fold(
                            onSuccess = {
                                _errorMessage.value = "Profile updated successfully"
                            },
                            onFailure = { exception ->
                                _errorMessage.value = exception.message ?: "Failed to update profile"
                            }
                        )
                    },
                    onFailure = { exception ->
                        _errorMessage.value = exception.message ?: "Failed to get user data"
                    }
                )
            }
        } else {
            _errorMessage.value = "User not logged in"
        }
    }
}
