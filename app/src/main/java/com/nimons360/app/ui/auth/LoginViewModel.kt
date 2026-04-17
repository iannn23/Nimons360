package com.nimons360.app.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nimons360.app.data.remote.dto.LoginData
import com.nimons360.app.data.repository.AuthRepository
import com.nimons360.app.utils.NetworkResult
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableLiveData<NetworkResult<LoginData>>()
    val loginState: LiveData<NetworkResult<LoginData>> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = NetworkResult.Loading<LoginData>()
            val result = repository.login(email, password)
            _loginState.value = result
        }
    }
}