package com.nimons360.app.ui.auth

import com.nimons360.app.utils.NetworkResult

class LoginViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableLiveData<NetworkResult<LoginResponse>>()
    val loginState: LiveData<NetworkResult<LoginResponse>> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = NetworkResult.Loading()
            val result = repository.login(email, password)
            _loginState.value = result
        }
    }
}