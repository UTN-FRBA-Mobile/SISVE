package com.utn.sisve.repository

import com.utn.sisve.data.local.AmbulancePreferences
import com.utn.sisve.data.local.Entity.PendingLocationEntity
import com.utn.sisve.data.local.db.LocationDao
import com.utn.sisve.data.remote.ApiService
import com.utn.sisve.data.remote.dto.DispatchResponse
import com.utn.sisve.data.remote.dto.FcmTokenRequest
import com.utn.sisve.data.remote.dto.LocationRequest
import com.utn.sisve.data.remote.dto.LoginRequest
import com.utn.sisve.data.remote.dto.LoginResponse
import com.utn.sisve.domain.model.AmbulanceStatus
import javax.inject.Inject
import retrofit2.HttpException

class ApiRepository @Inject constructor(
    private val apiService: ApiService,
    private val locationDao: LocationDao,
    private val preferences: AmbulancePreferences
) {


    // TODO: Esta mockeado y hardcodeado, modificar cuando este el back

    suspend fun login(ambulanceId: String, pin: String): LoginResponse {
        return apiService.login(LoginRequest(ambulanceId, pin))
    }

    suspend fun registerDeviceToken(token: String) {
        val response = apiService.registerDeviceToken(FcmTokenRequest(token))
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    suspend fun linkAmbulanceToken(ambulanceId: String, token: String) {
        val response = apiService.linkAmbulanceToken(
            com.utn.sisve.data.remote.dto.LinkAmbulanceTokenRequest(ambulanceId, token)
        )
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    suspend fun unlinkAmbulanceToken(ambulanceId: String, token: String) {
        try {
            apiService.unlinkAmbulanceToken(
                com.utn.sisve.data.remote.dto.LinkAmbulanceTokenRequest(ambulanceId, token)
            )
        } catch (_: Exception) {}
    }

    suspend fun sendLocation(latitude: Double, longitude: Double) {
        val request = LocationRequest(
            ambulanceId = preferences.getAmbulanceId(),
            latitude = latitude,
            longitude = longitude,
            timestamp = System.currentTimeMillis()
        )
        try {
            apiService.sendLocation(request)
        } catch (e: Exception) {
            locationDao.insert(
                PendingLocationEntity(
                    ambulanceId = preferences.getAmbulanceId(),
                    latitude = latitude,
                    longitude = longitude
                )
            )
        }
    }

    suspend fun updateStatus(status: AmbulanceStatus) {
        val response = apiService.updateStatus(com.utn.sisve.data.remote.dto.StatusUpdateRequest(preferences.getAmbulanceId(), status))
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    suspend fun getDispatch(dispatchId: String): DispatchResponse =
        apiService.getDispatch(dispatchId)

    suspend fun getServiceHistory(
        operatorId: String,
        ambulanceId: String? = null
    ): List<com.utn.sisve.data.remote.dto.ServiceHistoryItemDto> {
        return apiService.getServiceHistory(operatorId, ambulanceId).serviceRequests
    }

    suspend fun respondDispatch(dispatchId: String, accepted: Boolean) {
        val response = apiService.respondDispatch(dispatchId, accepted)
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    /** Pide al servidor el centro de salud de derivacion. Devuelve null si falla. */
    suspend fun requestTransportDestination(
        dispatchId: String
    ): com.utn.sisve.data.remote.dto.TransportDestination? =
        try {
            apiService.requestTransportDestination(dispatchId).transportDestination
        } catch (_: Exception) {
            null
        }

    suspend fun finalizeDispatch() {
        try {
            apiService.finalizeDispatch()
        } catch (_: Exception) {}
    }

    suspend fun cancelDispatch() {
        try {
            apiService.cancelDispatch()
        } catch (_: Exception) {}
    }

    suspend fun sendPendingLocations() {
        val pending = locationDao.getAll()
        pending.forEach { location ->
            try {
                apiService.sendLocation(
                    LocationRequest(
                        ambulanceId = location.ambulanceId,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        timestamp = location.timestamp
                    )
                )
                locationDao.delete(location)
            } catch (e: Exception) {
                return
            }
        }
    }
}