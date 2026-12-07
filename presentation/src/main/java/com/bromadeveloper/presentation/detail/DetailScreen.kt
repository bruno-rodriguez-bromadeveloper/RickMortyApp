package com.bromadeveloper.presentation.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.presentation.R
import com.bromadeveloper.presentation.detail.DetailContract.DetailEvent
import com.valentinilk.shimmer.shimmer

/**
 * Composable screen for displaying detailed information of a character.
 *
 * @property characterId Unique identifier of the character to load.
 * @property viewModel [DetailViewModel] managing detail UI state and events.
 * @property onBackClick Callback invoked when back action is triggered.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    characterId: Int,
    viewModel: DetailViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(characterId) {
        viewModel.onEvent(DetailEvent.OnLoadDetail(characterId))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.character?.name ?: stringResource(R.string.detail_top_bar_title),
                        modifier = Modifier.testTag("detail_top_bar_title")
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> {
                    ShimmerDetailContent()
                }
                state.error != null -> {
                    Text(text = state.error ?: stringResource(R.string.unknown_error), color = Color.Red)
                }
                state.character != null -> {
                    state.character?.let { character ->
                        CharacterDetailContent(character = character)
                    }
                }
            }
        }
    }
}

/**
 * Composable rendering character detail attributes.
 *
 * @property character [CharacterDetail] data to display.
 */
@Composable
fun CharacterDetailContent(
    character: CharacterDetail
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = character.image,
            contentDescription = character.name,
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                DetailRow(label = stringResource(R.string.label_status), value = character.status)
                DetailRow(label = stringResource(R.string.label_species), value = character.species)
                DetailRow(label = stringResource(R.string.label_gender), value = character.gender)
                DetailRow(label = stringResource(R.string.label_type), value = character.type.ifBlank { stringResource(R.string.value_none) })
                DetailRow(label = stringResource(R.string.label_origin), value = character.originName)
                DetailRow(label = stringResource(R.string.label_location), value = character.locationName)
            }
        }
    }
}

/**
 * Composable rendering a single label-value row in the detail card.
 *
 * @property label Attribute name.
 * @property value Attribute value.
 */
@Composable
fun DetailRow(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(text = label, color = Color.Gray)
        Text(text = value)
    }
}

/**
 * Composable rendering shimmer loading placeholders for the detail screen.
 */
@Composable
fun ShimmerDetailContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .shimmer(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .size(160.dp),
            shape = CircleShape
        ) {}
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            shape = RoundedCornerShape(12.dp)
        ) {}
    }
}
