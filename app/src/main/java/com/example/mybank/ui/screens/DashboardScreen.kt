package com.example.mybank.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.scale
import com.example.mybank.data.model.Account
import com.example.mybank.ui.components.SimpleLineChart
import com.example.mybank.ui.viewmodel.BankViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: BankViewModel,
    onLogout: () -> Unit,
    onAccountClick: (String) -> Unit
) {
    val accounts by viewModel.accounts.collectAsState(initial = emptyList())
    val rawTransactions by viewModel.transactions.collectAsState(initial = emptyList())
    val transactions = rawTransactions.filter { !it.description.startsWith("TRF-HIDDEN") }
    val totalHistory = listOf(15000.0, 15200.0, 14800.0, 16000.0, 16500.0, 17000.0, 17500.0)

    val isRefreshing by viewModel.isRefreshing.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) { viewModel.refresh() }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FloatingOrbs() // Reuse the orbs component

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                FloatingNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
            }
        ) { padding ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.padding(padding).fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    contentPadding = PaddingValues(bottom = 100.dp, top = 20.dp)
                ) {
                    // HEADER
                    item {
                        DashboardHeader(onLogout = {
                            viewModel.logoutUser()
                            onLogout()
                        })
                    }

                    // ACCOUNTS
                    item {
                        Column {
                            Text("Portefeuille", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.height(16.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(end = 20.dp)
                            ) {
                                items(accounts) { account ->
                                    ModernAccountCard(account = account, onClick = { onAccountClick(account.id) })
                                }
                            }
                        }
                    }

                    // GRAPH
                    item {
                        GlassCard {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Performance", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.height(16.dp))
                                SimpleLineChart(
                                    dataPoints = totalHistory,
                                    modifier = Modifier.fillMaxWidth().height(140.dp),
                                    lineColor = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // TRANSACTIONS
                    item {
                        Text("Transactions Récentes", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    itemsIndexed(transactions) { index, transaction ->
                        AnimatedTransactionItem(transaction, index)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardHeader(onLogout: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Bon retour,", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            Text("Admin Professional", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
        IconButton(
            onClick = onLogout,
            modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
        ) {
            Icon(Icons.Default.Logout, contentDescription = "Logout", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun ModernAccountCard(account: Account, onClick: () -> Unit) {
    val accentColor = if (account.isFrozen) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(160.dp)
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(account.accountName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Icon(
                    imageVector = if (account.isFrozen) Icons.Default.Lock else Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = accentColor.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text("${account.balance} ${account.currency}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (account.isFrozen) "STATUT: GELÉ" else "STATUT: ACTIF", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
fun GlassCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
        content = { content() }
    )
}

@Composable
fun FloatingNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .height(64.dp)
                .fillMaxWidth(0.9f)
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape),
            color = Color(0xCC050B18), // Deep Navy semi-transparent
            shape = CircleShape,
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavItem(icon = Icons.Default.History, label = "Transactions", isSelected = selectedTab == 0) { onTabSelected(0) }
                NavItem(icon = Icons.Default.Person, label = "Profil", isSelected = selectedTab == 1) { onTabSelected(1) }
                NavItem(icon = Icons.Default.Settings, label = "Réglages", isSelected = selectedTab == 2) { onTabSelected(2) }
            }
        }
    }
}

@Composable
fun NavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val color by animateColorAsState(if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.4f), label = "color")
    val scale by animateFloatAsState(if (isSelected) 1.1f else 1.0f, label = "scale")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        ).scale(scale)
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
        if (isSelected) {
            Box(modifier = Modifier.size(4.dp).background(color, CircleShape).padding(top = 4.dp))
        }
    }
}

// Reuse AnimatedTransactionItem and TransactionItem from previous implementation but with new theme colors
@Composable
fun AnimatedTransactionItem(transaction: com.example.mybank.data.model.BankTransaction, index: Int) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * 50L)
        visible = true
    }
    AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically { it / 2 }) {
        TransactionRow(transaction)
    }
}

@Composable
fun TransactionRow(transaction: com.example.mybank.data.model.BankTransaction) {
    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.02f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).background(
                    if (transaction.amount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (transaction.amount > 0) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = if (transaction.amount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.description, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(transaction.date, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            Text(
                "${if (transaction.amount > 0) "+" else ""}${transaction.amount} MAD",
                color = if (transaction.amount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
