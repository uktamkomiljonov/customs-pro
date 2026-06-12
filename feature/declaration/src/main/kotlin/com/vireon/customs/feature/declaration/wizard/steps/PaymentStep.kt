package com.vireon.customs.feature.declaration.wizard.steps

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vireon.customs.feature.declaration.wizard.DeclarationItemDraft

@Composable
fun PaymentStep(
    items: List<DeclarationItemDraft>
) {
    val totalValue = items.sumOf { it.valueUsd }
    val estimatedDuty = totalValue * 0.15 // Примерная ставка 15%
    val estimatedVat = (totalValue + estimatedDuty) * 0.12 // НДС 12%
    val total = totalValue + estimatedDuty + estimatedVat

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Оплата",
            style = MaterialTheme.typography.titleLarge
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Text(
                text = "💡 После подачи декларации будет сформирован счёт с УИН для оплаты",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Предварительный расчёт",
                    style = MaterialTheme.typography.titleMedium
                )

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                PaymentRow("Стоимость товаров", "$${totalValue}")
                PaymentRow("Пошлина (~15%)", "$${estimatedDuty}")
                PaymentRow("НДС (12%)", "$${estimatedVat}")

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ИТОГО",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "$${String.format("%.2f", total)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Text(
            text = "Точная сумма будет рассчитана после проверки декларации",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PaymentRow(label: String, value: String) {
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