package com.example.mybank.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mybank.data.model.Account

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferDialog(
    accountList: List<Account>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double) -> Unit // returns (SourceID, TargetID, Amount)
) {
    // --- STATE ---

    // 1. Source Account (Defaults to the first one)
    var sourceExpanded by remember { mutableStateOf(false) }
    var selectedSource by remember { mutableStateOf(accountList.firstOrNull()) }

    // 2. Target Account
    var targetExpanded by remember { mutableStateOf(false) }
    var selectedTarget by remember { mutableStateOf<Account?>(null) }

    // 3. Amount
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouveau Virement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                // --- DROPDOWN 1: SOURCE (DE) ---
                ExposedDropdownMenuBox(
                    expanded = sourceExpanded,
                    onExpandedChange = { sourceExpanded = !sourceExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSource?.accountName ?: "Sélectionner",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("De (Compte source)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sourceExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = sourceExpanded,
                        onDismissRequest = { sourceExpanded = false }
                    ) {
                        accountList.forEach { account ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(account.accountName, style = MaterialTheme.typography.bodyLarge)
                                        Text("${account.balance} MAD", style = MaterialTheme.typography.labelSmall)
                                    }
                                },
                                onClick = {
                                    selectedSource = account
                                    sourceExpanded = false
                                }
                            )
                        }
                    }
                }

                // --- DROPDOWN 2: TARGET (VERS) ---
                ExposedDropdownMenuBox(
                    expanded = targetExpanded,
                    onExpandedChange = { targetExpanded = !targetExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedTarget?.accountName ?: "Sélectionner",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Vers (Bénéficiaire)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = targetExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = targetExpanded,
                        onDismissRequest = { targetExpanded = false }
                    ) {
                        accountList.forEach { account ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(account.accountName, style = MaterialTheme.typography.bodyLarge)
                                        Text("ID: ${account.id}", style = MaterialTheme.typography.labelSmall)
                                    }
                                },
                                onClick = {
                                    selectedTarget = account
                                    targetExpanded = false
                                }
                            )
                        }
                    }
                }

                // --- AMOUNT INPUT ---
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Montant (MAD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amountDouble = amount.toDoubleOrNull()
                // Ensure both accounts are selected and amount is valid
                if (selectedSource != null && selectedTarget != null && amountDouble != null) {
                    onConfirm(selectedSource!!.id, selectedTarget!!.id, amountDouble)
                }
            }) {
                Text("Envoyer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}