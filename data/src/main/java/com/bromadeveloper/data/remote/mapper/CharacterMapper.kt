package com.bromadeveloper.data.remote.mapper

import com.bromadeveloper.data.remote.dto.CharacterDto
import com.bromadeveloper.data.remote.dto.CharacterResponseDto
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.model.CharacterSummary

/**
 * Maps [CharacterDto] to domain [CharacterSummary].
 */
fun CharacterDto.toDomainSummary(): CharacterSummary {
    return CharacterSummary(
        id = id,
        name = name,
        status = status,
        species = species,
        image = image
    )
}

/**
 * Maps [CharacterDto] to domain [CharacterDetail].
 */
fun CharacterDto.toDomainDetail(): CharacterDetail {
    return CharacterDetail(
        id = id,
        name = name,
        status = status,
        species = species,
        type = type,
        gender = gender,
        originName = origin?.name.orEmpty(),
        locationName = location?.name.orEmpty(),
        image = image
    )
}

/**
 * Maps [CharacterResponseDto] to domain [CharacterSearchPage].
 */
fun CharacterResponseDto.toDomain(page: Int): CharacterSearchPage {
    return CharacterSearchPage(
        results = results.map { it.toDomainSummary() },
        hasNextPage = info.next != null,
        totalPages = info.pages
    )
}
