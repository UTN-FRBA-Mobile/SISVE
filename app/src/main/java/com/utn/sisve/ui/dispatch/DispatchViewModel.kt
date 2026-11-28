package com.utn.sisve.ui.dispatch

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utn.sisve.R
import com.utn.sisve.domain.model.DispatchCall
import com.utn.sisve.location.ActiveDispatchStore
import com.utn.sisve.repository.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DispatchUiState(
    val call: DispatchCall? = null,
    val isLoading: Boolean = true,
    val isAccepted: Boolean = false,
    val isRejected: Boolean = false,
    val isResponding: Boolean = false,
    // Segundos que quedan para responder; al llegar a cero la emergencia se rechaza sola.
    val secondsLeft: Int? = null,
    val timedOut: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DispatchViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val activeDispatchStore: ActiveDispatchStore,
    private val apiRepository: ApiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DispatchUiState())
    val uiState: StateFlow<DispatchUiState> = _uiState.asStateFlow()

    private var timeoutJob: Job? = null

    /**
     * Arranca la cuenta regresiva para responder. Si se agota sin respuesta,
     * la emergencia se rechaza automaticamente.
     */
    private fun startResponseTimeout() {
        timeoutJob?.cancel()
        timeoutJob = viewModelScope.launch {
            for (remaining in RESPONSE_TIMEOUT_SECONDS downTo 1) {
                _uiState.update { it.copy(secondsLeft = remaining) }
                delay(1_000)
            }
            _uiState.update { it.copy(secondsLeft = 0, timedOut = true) }

            val state = _uiState.value
            if (!state.isAccepted && !state.isRejected && !state.isResponding) {
                rejectDispatch()
            }
        }
    }

    override fun onCleared() {
        timeoutJob?.cancel()
        super.onCleared()
    }

    fun loadCall(callId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val call = if (callId == "TEST-001") {
                    DispatchCall(
                        id = callId,
                        address = context.getString(R.string.dispatch_sample_address),
                        emergencyType = context.getString(R.string.dispatch_sample_type),
                        description = context.getString(R.string.dispatch_sample_description),
                        priority = "ALTA",
                        latitude = -34.5981,
                        longitude = -58.4202
                    )
                } else {
                    apiRepository.getDispatch(callId).let { dispatch ->
                        DispatchCall(
                            id = dispatch.id,
                            address = dispatch.address,
                            emergencyType = dispatch.emergencyType,
                            description = dispatch.description,
                            priority = dispatch.priority ?: "ALTA",
                            latitude = dispatch.latitude,
                            longitude = dispatch.longitude
                        )
                    }
                }

                activeDispatchStore.setPending(call)
                _uiState.update { it.copy(isLoading = false, call = call) }
                startResponseTimeout()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = context.getString(R.string.dispatch_load_error)
                    )
                }
            }
        }
    }

    fun acceptDispatch() {
        timeoutJob?.cancel()
        viewModelScope.launch {
            val call = _uiState.value.call ?: return@launch
            _uiState.update { it.copy(isResponding = true, error = null) }

            try {
                if (call.id != "TEST-001") {
                    apiRepository.respondDispatch(call.id, accepted = true)
                }
                activeDispatchStore.set(call)
                _uiState.update { it.copy(isResponding = false, isAccepted = true) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isResponding = false,
                        error = context.getString(R.string.dispatch_response_error)
                    )
                }
            }
        }
    }

    /**
     * Desestima la alerta al salir de la pantalla sin responder.
     * Avisa al servidor igual que un rechazo: si no, la solicitud queda PENDING
     * y bloquea las emergencias siguientes de esta ambulancia.
     */
    fun dismissDispatch() {
        val state = _uiState.value
        if (state.isAccepted || state.isRejected || state.isResponding) return
        rejectDispatch()
    }

    fun rejectDispatch() {
        timeoutJob?.cancel()
        viewModelScope.launch {
            val call = _uiState.value.call ?: return@launch
            _uiState.update { it.copy(isResponding = true, error = null) }

            try {
                if (call.id != "TEST-001") {
                    apiRepository.respondDispatch(call.id, accepted = false)
                }
                activeDispatchStore.clearPending()
                _uiState.update { it.copy(isResponding = false, isRejected = true) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isResponding = false,
                        error = context.getString(R.string.dispatch_response_error)
                    )
                }
            }
        }
    }

    private companion object {
        const val RESPONSE_TIMEOUT_SECONDS = 50
    }
}
