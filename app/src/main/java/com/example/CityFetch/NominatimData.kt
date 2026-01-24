package com.example.CityFetch

import com.google.gson.annotations.SerializedName

data class NominatimResponse(
    @SerializedName("place_id") val placeId: Long?,
    @SerializedName("lat") val lat: String?,
    @SerializedName("lon") val lon: String?,
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("address") val address: Address?
)

data class Address(
    @SerializedName("building") val building: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("state") val state: String?,
    @SerializedName("country") val country: String?,
    @SerializedName("postcode") val postcode: String?
)