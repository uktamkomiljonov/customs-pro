package com.vireon.customs.feature.declaration.wizard.steps

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vireon.customs.domain.model.Gender
import com.vireon.customs.domain.model.PersonInfo

@Composable
fun PartiesStep(
    personInfo: PersonInfo?,
    onUpdatePerson: (PersonInfo) -> Unit
) {
    var surname by remember { mutableStateOf(personInfo?.surname ?: "") }
    var name by remember { mutableStateOf(personInfo?.name ?: "") }
    var passportSeries by remember { mutableStateOf(personInfo?.passportSeries ?: "") }
    var passportNumber by remember { mutableStateOf(personInfo?.passportNumber ?: "") }
    var citizenship by remember { mutableStateOf(personInfo?.citizenship ?: "") }

    LaunchedEffect(surname, name, passportSeries, passportNumber, citizenship) {
        if (surname.isNotBlank() && name.isNotBlank()) {
            onUpdatePerson(
                PersonInfo(
                    surname = surname,
                    name = name,
                    birthDate = null,
                    gender = Gender.UNSPECIFIED,
                    passportSeries = passportSeries,
                    passportNumber = passportNumber,
                    citizenship = citizenship,
                    residenceCountry = null
                )
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Данные декларанта",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = surname,
            onValueChange = { surname = it },
            label = { Text("Фамилия") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = passportSeries,
                onValueChange = { passportSeries = it },
                label = { Text("Серия") },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = passportNumber,
                onValueChange = { passportNumber = it },
                label = { Text("Номер паспорта") },
                modifier = Modifier.weight(2f)
            )
        }

        OutlinedTextField(
            value = citizenship,
            onValueChange = { citizenship = it },
            label = { Text("Гражданство") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}