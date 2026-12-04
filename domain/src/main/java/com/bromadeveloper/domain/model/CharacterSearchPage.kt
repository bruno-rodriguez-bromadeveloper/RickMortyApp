package com.bromadeveloper.domain.model

/**
 * Represents a page of character search results along with pagination metadata.
 *
 * @property results List of character summaries on this page.
 * @property hasNextPage Indicates whether there is a next page available.
 * @property totalPages Total number of available pages.
 */
data class CharacterSearchPage(
    val results: List<CharacterSummary>,
    val hasNextPage: Boolean,
    val totalPages: Int
)
