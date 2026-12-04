package com.example.mobileapplicationdevelopment.ui.games

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobileapplicationdevelopment.ui.AppViewModelProvider
import com.example.mobileapplicationdevelopment.ui.components.EmptyStateView
import com.example.mobileapplicationdevelopment.ui.components.GameCard
import com.example.mobileapplicationdevelopment.ui.components.SearchBarRow
import com.example.mobileapplicationdevelopment.ui.components.StateContentLayout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    onGameClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GamesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.onEvent(GamesEvent.OnDismissError)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Игры") },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(GamesEvent.OnRefresh) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Обновить"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    })
                }
        ) {
            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchBarRow(
                    query = uiState.query,
                    placeholder = "Поиск",
                    onQueryChange = { viewModel.onEvent(GamesEvent.OnQueryChange(it)) },
                    onSearch = { viewModel.onEvent(GamesEvent.OnSearch) }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !uiState.showFavoritesOnly,
                        onClick = {
                            if (uiState.showFavoritesOnly) {
                                viewModel.onEvent(GamesEvent.OnToggleFavoritesFilter)
                            }
                        },
                        label = { Text(text = "Все") }
                    )
                    FilterChip(
                        selected = uiState.showFavoritesOnly,
                        onClick = {
                            if (!uiState.showFavoritesOnly) {
                                viewModel.onEvent(GamesEvent.OnToggleFavoritesFilter)
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null
                            )
                        },
                        label = { Text(text = "Избранное (${uiState.favoritesCount})") }
                    )
                }
            }

            StateContentLayout(
                isLoading = uiState.isLoading,
                isEmpty = uiState.games.isEmpty(),
                errorMessage = uiState.errorMessage,
                onRetry = { viewModel.onEvent(GamesEvent.OnRefresh) },
                emptyContent = {
                    EmptyStateView(
                        title = if (uiState.showFavoritesOnly) "Избранное пусто" else "Игры не найдены",
                        subtitle = if (uiState.showFavoritesOnly) {
                            "Добавьте игры сердечком, чтобы они были доступны оффлайн"
                        } else {
                            "Введите название игры или обновите список"
                        }
                    )
                }
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.games,
                        key = { it.id }
                    ) { game ->
                        GameCard(
                            game = game,
                            onClick = { onGameClick(game.id) },
                            onToggleFavorite = {
                                viewModel.onEvent(GamesEvent.OnToggleFavorite(game.id))
                            }
                        )
                    }
                }
            }
        }
    }
}
