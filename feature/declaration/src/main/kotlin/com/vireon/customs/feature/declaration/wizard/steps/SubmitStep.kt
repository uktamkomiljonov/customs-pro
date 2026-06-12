package com.vireon.customs.feature.declaration.wizard.steps

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SubmitStep(
    declarationId: String?,
    isSubmitting: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Готово к отправке",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Проверьте данные и нажмите \"Отправить\" для подачи декларации",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.weight(1f))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Чек-лист",
                    style = MaterialTheme.typography.titleMedium
                )

                ChecklistItem("✓ Товары добавлены", true)
                ChecklistItem("✓ Документы загружены", true)
                ChecklistItem("✓ Данные декларанта заполнены", true)
                ChecklistItem("✓ Цель поездки указана", true)
            }
        }

        if (isSubmitting) {
            CircularProgressIndicator()
            Text(
                text = "Отправка декларации...",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ChecklistItem(text: String, completed: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (completed) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}