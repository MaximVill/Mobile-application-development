package com.example.mobileapplicationdevelopment.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobileapplicationdevelopment.ui.AppViewModelProvider
import com.example.mobileapplicationdevelopment.ui.components.EmptyStateView
import com.example.mobileapplicationdevelopment.ui.components.FeedItemCard
import com.example.mobileapplicationdevelopment.ui.components.RawgApiKeyDialog
import com.example.mobileapplicationdevelopment.ui.components.StateContentLayout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    var showApiKeyDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.onEvent(FeedEvent.OnDismissError)
    }

    if (showApiKeyDialog) {
        RawgApiKeyDialog(
            currentKey = uiState.customRawgApiKey,
            onDismiss = { showApiKeyDialog = false },
            onSave = { newKey ->
                viewModel.onEvent(FeedEvent.OnSaveApiKey(newKey))
                showApiKeyDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Новости и раздачи") },
                actions = {
                    IconButton(onClick = { showApiKeyDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = "Настроить RAWG API ключ"
                        )
                    }
                    IconButton(onClick = { viewModel.onEvent(FeedEvent.OnRefresh) }) {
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
        ) {
            PrimaryTabRow(selectedTabIndex = uiState.selectedTab.ordinal) {
                Tab(
                    selected = uiState.selectedTab == FeedTab.NEWS,
                    onClick = { viewModel.onEvent(FeedEvent.OnSelectTab(FeedTab.NEWS)) },
                    text = { Text("Новости") }
                )
                Tab(
                    selected = uiState.selectedTab == FeedTab.GIVEAWAYS,
                    onClick = { viewModel.onEvent(FeedEvent.OnSelectTab(FeedTab.GIVEAWAYS)) },
                    text = { Text("Раздачи") }
                )
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when (uiState.selectedTab) {
                FeedTab.NEWS -> {
                    StateContentLayout(
                        isLoading = uiState.isLoading,
                        isEmpty = uiState.news.isEmpty(),
                        errorMessage = uiState.errorMessage,
                        onRetry = { viewModel.onEvent(FeedEvent.OnRefresh) },
                        emptyContent = {
                            EmptyStateView(
                                title = "Новостей пока нет",
                                subtitle = "Нажмите обновить для загрузки ленты StopGame"
                            )
                        }
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = uiState.news,
                                key = { it.link }
                            ) { item ->
                                FeedItemCard(
                                    title = item.title,
                                    subtitle = listOf(item.source, item.pubDate)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    onClick = { uriHandler.openUri(item.link) },
                                    trailingContent = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Открыть"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                FeedTab.GIVEAWAYS -> {
                    StateContentLayout(
                        isLoading = uiState.isLoading,
                        isEmpty = uiState.giveaways.isEmpty(),
                        errorMessage = uiState.errorMessage,
                        onRetry = { viewModel.onEvent(FeedEvent.OnRefresh) },
                        emptyContent = {
                            EmptyStateView(
                                title = "Раздачи не найдены",
                                subtitle = "Нажмите обновить для загрузки списка с FreeSteam"
                            )
                        }
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = uiState.giveaways,
                                key = { it.link }
                            ) { item ->
                                FeedItemCard(
                                    title = item.title,
                                    subtitle = "FreeSteam",
                                    onClick = { uriHandler.openUri(item.link) },
                                    trailingContent = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Открыть"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
