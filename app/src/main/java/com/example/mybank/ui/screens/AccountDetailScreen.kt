package com.example.mybank.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mybank.ui.theme.*
import com.example.mybank.ui.components.SimpleLineChart
import com.example.mybank.ui.viewmodel.BankViewModel

@Composable
fun AccountDetailScreen(
    accountId: String,
    viewModel: BankViewModel,
    onBack: () -> Unit,
    onNavigateToSend: () -> Unit,
    onNavigateToDeposit: () -> Unit
) {
    val allAccounts by viewModel.accounts.collectAsState(initial = emptyList())
    val account = allAccounts.find { it.id == accountId }

    var showFreezeDialog by remember { mutableStateOf(false) }
    val history7d = listOf(130.0, 100.0, 150.0, 140.0, 160.0, 155.0, 170.0)

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(6000)
            viewModel.refresh()
        }
    }

    if (account == null) return

    val accentColor = if (account.isFrozen) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FloatingOrbs() // Floating background elements

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(account.accountName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(48.dp))

            // HERO BALANCE
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Solde Disponible", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text("${account.balance} ${account.currency}", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                if (account.isFrozen) {
                    Box(
                        modifier = Modifier.padding(top = 16.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)).padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("COMPTE GELÉ", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // CHART Glass Card
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timeline, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Activité hebdomadaire", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    SimpleLineChart(
                        dataPoints = history7d,
                        lineColor = accentColor,
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // ACTION BUTTONS (Floating Glass Style)
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ModernActionButton(icon = Icons.Default.Send, label = "Envoyer", color = MaterialTheme.colorScheme.secondary, isEnabled = !account.isFrozen) { onNavigateToSend() }
                ModernActionButton(icon = Icons.Default.Add, label = "Créditer", color = MaterialTheme.colorScheme.primary, isEnabled = !account.isFrozen) { onNavigateToDeposit() }
                ModernActionButton(
                    icon = if (account.isFrozen) Icons.Default.LockOpen else Icons.Default.Lock,
                    label = if (account.isFrozen) "Débloquer" else "Geler",
                    color = if (account.isFrozen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                ) { showFreezeDialog = true }
            }
        }

        if (showFreezeDialog) {
            AlertDialog(
                onDismissRequest = { showFreezeDialog = false },
                containerColor = MidnightBlue,
                shape = RoundedCornerShape(24.dp),
                title = { Text(if (account.isFrozen) "Débloquer" else "Geler le compte", color = Color.White) },
                text = { Text("Voulez-vous modifier le statut de ce compte ?", color = TextSecondary) },
                confirmButton = {
                    Button(
                        onClick = { viewModel.toggleFreeze(account); showFreezeDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = if (account.isFrozen) GlowingCyan else NegativePink, contentColor = Color.Black)
                    ) { Text("Confirmer") }
                },
                dismissButton = {
                    TextButton(onClick = { showFreezeDialog = false }) { Text("Annuler", color = TextSecondary) }
                }
            )
        }
    }
}

@Composable
fun ModernActionButton(
    icon: ImageVector,
    label: String,
    color: Color,
    isEnabled: Boolean = true,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.9f else 1f, label = "scale")

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(scale)) {
        Surface(
            onClick = onClick,
            enabled = isEnabled,
            interactionSource = interactionSource,
            shape = CircleShape,
            color = if (isEnabled) color.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
            modifier = Modifier.size(64.dp).border(1.dp, if (isEnabled) color.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.1f), CircleShape)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = if (isEnabled) color else Color.White.copy(alpha = 0.2f), modifier = Modifier.size(28.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(label, color = if (isEnabled) Color.White else Color.White.copy(alpha = 0.3f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
