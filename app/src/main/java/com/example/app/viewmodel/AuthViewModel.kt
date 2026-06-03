package com.example.app.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthState(
    val user: FirebaseUser? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val avatarUri: Uri? = null
)

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _authState = MutableStateFlow(AuthState(user = auth.currentUser))
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun registerWithEmail(email: String, password: String) {
        _authState.value = _authState.value.copy(isLoading = true, error = null)
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                _authState.value = AuthState(user = result.user)
            }
            .addOnFailureListener { e ->
                _authState.value = AuthState(error = e.message)
            }
    }

    fun loginWithEmail(email: String, password: String) {
        _authState.value = _authState.value.copy(isLoading = true, error = null)
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                _authState.value = AuthState(user = result.user)
            }
            .addOnFailureListener { e ->
                _authState.value = AuthState(error = e.message)
            }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState(user = null)
    }

    fun uploadAvatar(uri: Uri) {
        val user = auth.currentUser ?: return
        _authState.value = AuthState(user = user, avatarUri = uri)
    }
}