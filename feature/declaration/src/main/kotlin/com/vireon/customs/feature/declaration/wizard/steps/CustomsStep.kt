package com.vireon.customs.feature.declaration.wizard.steps

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vireon.customs.domain.model.TripPurpose

@Composable
fun CustomsStep(
    purpose: TripPurpose?,
    onUpdatePurpose: (TripPurpose) -> Unit
) {
    var expandedPurpose by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Таможенные данные",
            style = MaterialTheme.typography.titleLarge
        )

        ExposedDropdownMenuBox(
            expanded = expandedPurpose,
            onExpandedChange = { expandedPurpose = it }
        ) {
            OutlinedTextField(
                value = purpose?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Цель поездки") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPurpose) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedPurpose,
                onDismissRequest = { expandedPurpose = false }
            ) {
                TripPurpose.values().forEach { p ->
                    DropdownMenuItem(
                        text = { Text(getPurposeLabel(p)) },
                        onClick = {
                            onUpdatePurpose(p)
                            expandedPurpose = false
                        }
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
            Text(
                text = "ℹ️ Выбор цели поездки влияет на применяемые льготы и ставки пошлин",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun getPurposeLabel(purpose: TripPurpose): String = when (purpose) {
    TripPurpose.SERVICE -> "Служебная"
    TripPurpose.STUDY -> "Учёба"
    TripPurpose.WORK -> "Работа"
    TripPurpose.TOURISM -> "Туризм"
    TripPurpose.FAMILY -> "Посещение семьи"
    TripPurpose.MEDICAL -> "Лечение"
    TripPurpose.RESIDENCY -> "ПМЖ/Проживание"
    TripPurpose.COMMERCE -> "Коммерция"
}