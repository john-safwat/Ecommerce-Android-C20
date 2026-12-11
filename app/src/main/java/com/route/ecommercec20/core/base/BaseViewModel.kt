package com.route.ecommercec20.core.base

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import com.route.ecommercec20.features.auth.presentation.login.LoginState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

abstract class BaseViewModel<S , A> : ViewModel() {

    abstract fun createState():S
    protected val state : MutableStateFlow<S> = MutableStateFlow(createState())
    val stateFlow = state.asStateFlow()

    abstract fun doAction(action:A)

    inline fun <T> MutableState<T>.updateState(function: (T) -> T) {
        value = function(value)
    }
}