package com.utn.sisve.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de `POST dispatch/{id}/transport-destination`.
 * El servidor asigna un centro de salud publico a una solicitud ya aceptada.
 */
data class TransportDestinationResponse(
    @SerializedName("dispatchId") val dispatchId: String,
    @SerializedName("transportDestination") val transportDestination: TransportDestination?
)

data class TransportDestination(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)
