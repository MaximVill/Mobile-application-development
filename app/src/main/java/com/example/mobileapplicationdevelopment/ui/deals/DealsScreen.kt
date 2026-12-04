package com.example.mobileapplicationdevelopment.ui.deals

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobileapplicationdevelopment.ui.AppViewModelProvider
import com.example.mobileapplicationdevelopment.ui.components.DealCard
import com.example.mobileapplicationdevelopment.ui.components.EmptyStateView
import com.example.mobileapplicationdevelopment.ui.components.SearchBarRow
import com.example.mobileapplicationdevelopment.ui.components.StateContentLayout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealsScreen(
    initialQuery: String? = null,
    modifier: Modifier = Modifier,
    viewModel: DealsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(initialQuery) {
        if (!initialQuery.isNullOrBlank()) {
            viewModel.onEvent(DealsEvent.OnQueryChange(initialQuery))
            viewModel.onEvent(DealsEvent.OnSearch)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.onEvent(DealsEvent.OnDismissError)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Скидки и цены") },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(DealsEvent.OnRefresh) }) {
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
                    onQueryChange = { viewModel.onEvent(DealsEvent.OnQueryChange(it)) },
                    onSearch = { viewModel.onEvent(DealsEvent.OnSearch) }
                )

                if (uiState.availableStores.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = uiState.selectedStore == null,
                                onClick = { viewModel.onEvent(DealsEvent.OnSelectStore(null)) },
                                label = { Text("Все магазины") }
                            )
                        }
                        items(uiState.availableStores) { store ->
                            FilterChip(
                                selected = uiState.selectedStore == store,
                                onClick = { viewModel.onEvent(DealsEvent.OnSelectStore(store)) },
                                label = { Text(store) }
                            )
                        }
                    }
                }
            }

            StateContentLayout(
                isLoading = uiState.isLoading,
                isEmpty = uiState.deals.isEmpty(),
                errorMessage = uiState.errorMessage,
                onRetry = { viewModel.onEvent(DealsEvent.OnRefresh) },
                emptyContent = {
                    EmptyStateView(
                        title = "Скидки не найдены",
                        subtitle = "Попробуйте другой запрос или сбросьте фильтр магазина"
                    )
                }
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.deals,
                        key = { it.dealId }
                    ) { deal ->
                        DealCard(
                            deal = deal,
                            onClick = { uriHandler.openUri(deal.dealUrl) }
                        )
                    }
                }
            }
        }
    }
}
