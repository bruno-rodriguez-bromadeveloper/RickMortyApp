package com.bromadeveloper.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object representing a character from the Rick and Morty API.
 */
data class CharacterDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("status") val status: String,
    @SerializedName("species") val species: String,
    @SerializedName("type") val type: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("origin") val origin: LocationDto?,
    @SerializedName("location") val location: LocationDto?,
    @SerializedName("image") val image: String
)

/**
 * Data Transfer Object representing location details within a character DTO.
 */
data class LocationDto(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String
)
