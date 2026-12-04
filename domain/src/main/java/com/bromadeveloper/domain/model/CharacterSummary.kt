package com.bromadeveloper.domain.model

/**
 * Represents a summarized view of a character for lists and search results.
 *
 * @property id Unique identifier of the character.
 * @property name Name of the character.
 * @property status Status of the character.
 * @property species Species of the character.
 * @property image URL of the character's avatar image.
 */
data class CharacterSummary(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val image: String
)
