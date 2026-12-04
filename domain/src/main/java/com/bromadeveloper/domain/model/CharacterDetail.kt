package com.bromadeveloper.domain.model

/**
 * Represents detailed information about a character for the detail screen.
 *
 * @property id Unique identifier of the character.
 * @property name Name of the character.
 * @property status Status of the character.
 * @property species Species of the character.
 * @property type Type or subspecies of the character.
 * @property gender Gender of the character.
 * @property originName Name of the character's origin location.
 * @property locationName Name of the character's current location.
 * @property image URL of the character's avatar image.
 */
data class CharacterDetail(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val originName: String,
    val locationName: String,
    val image: String
)
