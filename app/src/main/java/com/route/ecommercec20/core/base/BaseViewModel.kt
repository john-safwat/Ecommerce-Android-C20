package com.route.ecommercec20.core.base

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import com.route.ecommercec20.features.auth.presentation.login.LoginState
import com.route.ecommercec20.features.auth.presentation.login.LoginUIEvents
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel<S , A , UIE> : ViewModel() {

    abstract fun createState():S
    protected val state : MutableStateFlow<S> = MutableStateFlow(createState())
    val stateFlow = state.asStateFlow()

    abstract fun doAction(action:A)

    inline fun <T> MutableState<T>.updateState(function: (T) -> T) {
        value = function(value)
    }

    private val _events = MutableSharedFlow<UIE>()
    val uiEvents = _events.asSharedFlow()

    fun emitNavigation(event:UIE){
        CoroutineScope(Dispatchers.IO).launch {
            _events.emit(event)
        }
    }
}