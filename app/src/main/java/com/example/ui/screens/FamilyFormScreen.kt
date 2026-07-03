package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.VanFeeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyFormScreen(
    viewModel: VanFeeViewModel,
    onNavigateBack: () -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var standard by remember { mutableStateOf("1st") }
    var parentName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var route by remember { mutableStateOf("") }
    var monthlyFeeAmount by remember { mutableStateOf("") }
    
    var standardExpanded by remember { mutableStateOf(false) }
    val standards = listOf("Junior KG", "Senior KG", "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th", "10th", "11th", "12th")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Student") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = studentName,
                onValueChange = { studentName = it },
                label = { Text("Student Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            ExposedDropdownMenuBox(
                expanded = standardExpanded,
                onExpandedChange = { standardExpanded = !standardExpanded }
            ) {
                OutlinedTextField(
                    value = standard,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Standard/Class") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = standardExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = standardExpanded,
                    onDismissRequest = { standardExpanded = false }
                ) {
                    standards.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                standard = selectionOption
                                standardExpanded = false
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = parentName,
                onValueChange = { parentName = it },
                label = { Text("Parent Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )
            OutlinedTextField(
                value = route,
                onValueChange = { route = it },
                label = { Text("Pickup Area/Route") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = monthlyFeeAmount,
                onValueChange = { monthlyFeeAmount = it },
                label = { Text("Monthly Fee Amount") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val fee = monthlyFeeAmount.toDoubleOrNull() ?: 0.0
                    viewModel.addFamily(studentName, standard, parentName, phoneNumber, route, fee)
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = studentName.isNotBlank() && parentName.isNotBlank() && monthlyFeeAmount.isNotBlank()
            ) {
                Text("Save Student")
            }
        }
    }
}
