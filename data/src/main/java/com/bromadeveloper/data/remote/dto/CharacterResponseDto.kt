package com.bromadeveloper.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object representing a paginated response of characters from the API.
 */
data class CharacterResponseDto(
    @SerializedName("info") val info: PageInfoResponseDto,
    @SerializedName("results") val results: List<CharacterDto>
)

/**
 * Data Transfer Object representing pagination metadata from the API.
 */
data class PageInfoResponseDto(
    @SerializedName("count") val count: Int,
    @SerializedName("pages") val pages: Int,
    @SerializedName("next") val next: String?,
    @SerializedName("prev") val prev: String?
)
