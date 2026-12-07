package com.bromadeveloper.presentation.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bromadeveloper.domain.model.CharacterSummary
import com.bromadeveloper.presentation.R
import com.bromadeveloper.presentation.search.SearchContract.SearchEvent
import com.valentinilk.shimmer.shimmer

/**
 * Composable screen for searching Rick and Morty characters.
 *
 * @property viewModel [SearchViewModel] managing UI state and events.
 * @property onNavigateToDetail Callback invoked when a character is selected for navigation.
 * @property onExit Callback invoked when the user exits the application.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onExit: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItemsCount = listState.layoutInfo.totalItemsCount
            lastVisibleItemIndex >= totalItemsCount - 3 && totalItemsCount > 0
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !state.isLoading && !state.isPagingLoading && state.hasNextPage) {
            viewModel.onEvent(SearchEvent.OnLoadMore)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.search_top_bar_title),
                        modifier = Modifier.testTag("search_top_bar_title")
                    )
                },
                actions = {
                    TextButton(onClick = onExit) {
                        Text(
                            text = stringResource(R.string.action_exit),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.onEvent(SearchEvent.OnQueryChanged(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_text_field"),
                placeholder = { Text(text = stringResource(R.string.search_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                state.isLoading -> {
                    ShimmerCharacterList()
                }
                state.error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.error ?: stringResource(R.string.unknown_error), color = Color.Red)
                    }
                }
                state.characters.isEmpty() && state.query.isNotBlank() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("search_no_results_box"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = stringResource(R.string.search_no_results))
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("search_results_list")
                    ) {
                        items(state.characters, key = { it.id }) { character ->
                            CharacterItem(character = character) {
                                viewModel.onEvent(SearchEvent.OnCharacterClicked(character.id))
                                onNavigateToDetail(character.id)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (state.isPagingLoading) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Composable item representing a single character summary card.
 *
 * @property character [CharacterSummary] data to display.
 * @property onClick Click action callback.
 */
@Composable
fun CharacterItem(
    character: CharacterSummary,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(text = character.name)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "${character.status} - ${character.species}")
            }
        }
    }
}

/**
 * Composable rendering shimmer loading placeholders for the character list.
 */
@Composable
fun ShimmerCharacterList() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .shimmer()
    ) {
        items(6) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp),
                shape = RoundedCornerShape(12.dp)
            ) {}
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
