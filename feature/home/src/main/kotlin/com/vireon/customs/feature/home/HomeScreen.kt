package com.vireon.customs.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vireon.customs.core.ui.components.card.CustomsCard
import com.vireon.customs.core.ui.components.skeleton.SkeletonLoader
import com.vireon.customs.domain.model.Declaration

@Composable
fun HomeScreen(
    onQuickCalcClick: () -> Unit,
    onCreateDeclaration: () -> Unit,
    onDeclarationClick: (String) -> Unit,
    onHsSearchClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customs Pro") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is HomeUiState.Loading -> LoadingContent(paddingValues)
            is HomeUiState.Success -> SuccessContent(
                paddingValues = paddingValues,
                state = state,
                onQuickCalcClick = {
                    viewModel.onQuickCalcClick()
                    onQuickCalcClick()
                },
                onCreateDeclaration = onCreateDeclaration,
                onDeclarationClick = {
                    viewModel.onDeclarationClick(it)
                    onDeclarationClick(it)
                },
                onHsSearchClick = onHsSearchClick
            )
            is HomeUiState.Error -> ErrorContent(
                paddingValues = paddingValues,
                message = state.message,
                onRetry = viewModel::retry
            )
        }
    }
}

@Composable
private fun LoadingContent(paddingValues: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SkeletonLoader(modifier = Modifier.fillMaxWidth().height(120.dp))
        SkeletonLoader(modifier = Modifier.fillMaxWidth().height(80.dp))
        SkeletonLoader(modifier = Modifier.fillMaxWidth().height(80.dp))
    }
}

@Composable
private fun SuccessContent(
    paddingValues: PaddingValues,
    state: HomeUiState.Success,
    onQuickCalcClick: () -> Unit,
    onCreateDeclaration: () -> Unit,
    onDeclarationClick: (String) -> Unit,
    onHsSearchClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick Actions Card
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Быстрые действия",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onQuickCalcClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Калькулятор")
                        }

                        OutlinedButton(
                            onClick = onHsSearchClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Поиск HS")
                        }
                    }

                    Button(
                        onClick = onCreateDeclaration,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Создать декларацию")
                    }
                }
            }
        }

        // Recent Declarations
        item {
            Text(
                text = "Последние дела",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (state.recentDeclarations.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Нет деклараций",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Создайте первую декларацию",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(
                items = state.recentDeclarations,
                key = { it.id }
            ) { declaration ->
                DeclarationCard(
                    declaration = declaration,
                    onClick = { onDeclarationClick(declaration.id) }
                )
            }
        }
    }
}

@Composable
private fun DeclarationCard(
    declaration: Declaration,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = declaration.number ?: "Черновик",
                    style = MaterialTheme.typography.titleMedium
                )

                AssistChip(
                    onClick = { },
                    label = { Text(declaration.status.name) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = when (declaration.status.name) {
                            "DRAFT" -> MaterialTheme.colorScheme.surfaceVariant
                            "PAID" -> MaterialTheme.colorScheme.secondaryContainer
                            "RELEASED" -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.tertiaryContainer
                        }
                    )
                )
            }

            Text(
                text = "${declaration.direction.name} • ${formatDate(declaration.createdAt)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorContent(
    paddingValues: PaddingValues,
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Ошибка загрузки",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Повторить")
        }
    }
}

private fun formatDate(timestamp: Long): String {
    // TODO: Proper date formatting
    return java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault())
        .format(java.util.Date(timestamp))
}