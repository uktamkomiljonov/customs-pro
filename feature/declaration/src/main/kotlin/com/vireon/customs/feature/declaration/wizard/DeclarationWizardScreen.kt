package com.vireon.customs.feature.declaration.wizard

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vireon.customs.feature.declaration.wizard.steps.*

@Composable
fun DeclarationWizardScreen(
    onBack: () -> Unit,
    onComplete: (String) -> Unit,
    viewModel: DeclarationWizardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSubmitted) {
        if (uiState.isSubmitted && uiState.declarationId != null) {
            onComplete(uiState.declarationId!!)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Декларация") },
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
        ) {
            // Progress Indicator
            LinearProgressIndicator(
                progress = viewModel.calculateProgress(),
                modifier = Modifier.fillMaxWidth()
            )

            // Step Label
            Text(
                text = "Шаг ${uiState.currentStep} из 6",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Error Display
            uiState.error?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Step Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                AnimatedContent(
                    targetState = uiState.currentStep,
                    label = "wizard_step"
                ) { step ->
                    when (step) {
                        1 -> GoodsStep(
                            items = uiState.items,
                            onAddItem = { viewModel.onEvent(WizardEvent.AddItem(it)) },
                            onRemoveItem = { viewModel.onEvent(WizardEvent.RemoveItem(it)) }
                        )
                        2 -> DocumentsStep(
                            documents = uiState.documents
                        )
                        3 -> PartiesStep(
                            personInfo = uiState.personInfo,
                            onUpdatePerson = { viewModel.onEvent(WizardEvent.UpdatePersonInfo(it)) }
                        )
                        4 -> CustomsStep(
                            purpose = uiState.purpose,
                            onUpdatePurpose = { viewModel.onEvent(WizardEvent.UpdatePurpose(it)) }
                        )
                        5 -> PaymentStep(
                            items = uiState.items
                        )
                        6 -> SubmitStep(
                            declarationId = uiState.declarationId,
                            isSubmitting = uiState.isSubmitting
                        )
                    }
                }
            }

            // Navigation Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.currentStep > 1) {
                    OutlinedButton(
                        onClick = { viewModel.onEvent(WizardEvent.PreviousStep) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Назад")
                    }
                }

                if (uiState.currentStep < 6) {
                    Button(
                        onClick = { viewModel.onEvent(WizardEvent.NextStep) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Далее")
                    }
                } else {
                    Button(
                        onClick = { viewModel.onEvent(WizardEvent.SubmitDeclaration) },
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isSubmitting
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Отправить")
                        }
                    }
                }
            }
        }
    }
}