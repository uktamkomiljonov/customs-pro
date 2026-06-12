package com.vireon.customs.feature.calculator

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun CalcScreen(
    onBack: () -> Unit,
    onUseInDeclaration: () -> Unit,
    onSearchHs: () -> Unit,
    viewModel: CalcViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Калькулятор") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Step Indicator
            StepIndicator(
                currentStep = uiState.currentStep,
                totalSteps = 3
            )

            // Error display
            uiState.error?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Step Content
            AnimatedContent(
                targetState = uiState.currentStep,
                label = "step_transition"
            ) { step ->
                when (step) {
                    1 -> Step1Content(
                        uiState = uiState,
                        onEvent = viewModel::onEvent
                    )
                    2 -> Step2Content(
                        uiState = uiState,
                        onEvent = viewModel::onEvent,
                        onSearchHs = onSearchHs
                    )
                    3 -> Step3Content(
                        uiState = uiState,
                        onUseInDeclaration = onUseInDeclaration
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.currentStep > 1 && uiState.currentStep < 3) {
                    OutlinedButton(
                        onClick = { viewModel.onEvent(CalcUiEvent.PreviousStep) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Назад")
                    }
                }

                if (uiState.currentStep < 2) {
                    Button(
                        onClick = { viewModel.onEvent(CalcUiEvent.NextStep) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Далее")
                    }
                } else if (uiState.currentStep == 2) {
                    Button(
                        onClick = { viewModel.onEvent(CalcUiEvent.Calculate) },
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isCalculating
                    ) {
                        if (uiState.isCalculating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Рассчитать")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepIndicator(
    currentStep: Int,
    totalSteps: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(totalSteps) { index ->
            LinearProgressIndicator(
                progress = if (index < currentStep) 1f else 0f,
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp),
                color = if (index < currentStep) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
        }
    }
}

@Composable
private fun Step1Content(
    uiState: CalcUiState,
    onEvent: (CalcUiEvent) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Шаг 1: Основные данные",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = uiState.valueUsd,
            onValueChange = { onEvent(CalcUiEvent.UpdateValueUsd(it)) },
            label = { Text("Стоимость товара") },
            modifier = Modifier.fillMaxWidth(),
            suffix = { Text("USD") }
        )

        var expandedCurrency by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandedCurrency,
            onExpandedChange = { expandedCurrency = it }
        ) {
            OutlinedTextField(
                value = uiState.currency,
                onValueChange = {},
                readOnly = true,
                label = { Text("Валюта") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCurrency) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedCurrency,
                onDismissRequest = { expandedCurrency = false }
            ) {
                listOf("USD", "EUR", "GBP", "CNY", "RUB").forEach { currency ->
                    DropdownMenuItem(
                        text = { Text(currency) },
                        onClick = {
                            onEvent(CalcUiEvent.UpdateCurrency(currency))
                            expandedCurrency = false
                        }
                    )
                }
            }
        }

        var expandedIncoterm by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandedIncoterm,
            onExpandedChange = { expandedIncoterm = it }
        ) {
            OutlinedTextField(
                value = uiState.incoterm,
                onValueChange = {},
                readOnly = true,
                label = { Text("Инкотермс") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedIncoterm) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedIncoterm,
                onDismissRequest = { expandedIncoterm = false }
            ) {
                listOf("CIF", "FOB", "EXW", "DDP", "DAP").forEach { term ->
                    DropdownMenuItem(
                        text = { Text(term) },
                        onClick = {
                            onEvent(CalcUiEvent.UpdateIncoterm(term))
                            expandedIncoterm = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = uiState.originCountry,
            onValueChange = { onEvent(CalcUiEvent.UpdateOriginCountry(it)) },
            label = { Text("Страна происхождения") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Step2Content(
    uiState: CalcUiState,
    onEvent: (CalcUiEvent) -> Unit,
    onSearchHs: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Шаг 2: Дата и HS-код",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = uiState.date,
            onValueChange = { onEvent(CalcUiEvent.UpdateDate(it)) },
            label = { Text("Дата декларации") },
            placeholder = { Text("YYYY-MM-DD") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.hsCode,
            onValueChange = { onEvent(CalcUiEvent.UpdateHsCode(it)) },
            label = { Text("HS-код товара") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                TextButton(onClick = onSearchHs) {
                    Text("Найти")
                }
            }
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Text(
                text = "💡 Курс валюты будет загружен автоматически по указанной дате",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun Step3Content(
    uiState: CalcUiState,
    onUseInDeclaration: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Результат расчёта",
            style = MaterialTheme.typography.titleLarge
        )

        if (uiState.breakdown != null) {
            val breakdown = uiState.breakdown

            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BreakdownRow("Стоимость USD", "$${breakdown.valueUsd}")
                    BreakdownRow("Курс ЦБ РУз", "${breakdown.exchangeRate} UZS")
                    Divider()
                    BreakdownRow("Стоимость UZS", "${breakdown.valueUzs.toInt()} UZS")
                    BreakdownRow(
                        "Пошлина (${(breakdown.dutyRate * 100).toInt()}%)",
                        "${breakdown.dutyAmount.toInt()} UZS"
                    )
                    BreakdownRow(
                        "НДС (${(breakdown.vatRate * 100).toInt()}%)",
                        "${breakdown.vatAmount.toInt()} UZS"
                    )
                    if (breakdown.exciseAmount > 0) {
                        BreakdownRow(
                            "Акциз (${(breakdown.exciseRate * 100).toInt()}%)",
                            "${breakdown.exciseAmount.toInt()} UZS"
                        )
                    }
                    Divider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ИТОГО",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${breakdown.grandTotal.toInt()} UZS",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Button(
                onClick = onUseInDeclaration,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Использовать в декларации")
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}