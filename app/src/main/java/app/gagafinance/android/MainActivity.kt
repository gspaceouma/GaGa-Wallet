package app.gagafinance.android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.unit.sp
import app.gagafinance.android.data.FirebaseClient
import com.google.firebase.auth.FirebaseUser

private val Navy = Color(0xFF0B1424)
private val Panel = Color(0xFF142238)
private val PanelSoft = Color(0xFF1A2B43)
private val Aqua = Color(0xFF35D6C5)
private val Muted = Color(0xFF9AAAC0)
private val White = Color(0xFFF4F7FB)
private val DividerColor = Color(0xFF263951)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GaGaWalletApp() }
    }
}

private data class Destination(val label: String, val icon: ImageVector)
private data class WalletTool(val title: String, val detail: String, val icon: ImageVector)

private val tools = listOf(
    WalletTool("Budgets", "Monthly plans and category limits", Icons.Filled.PieChart),
    WalletTool("Savings goals", "Track targets and progress", Icons.Filled.Savings),
    WalletTool("Loans", "Track money lent, borrowed and repayments", Icons.Filled.AccountBalanceWallet),
    WalletTool("Bills", "Due dates and recurring reminders", Icons.Filled.CalendarMonth),
    WalletTool("People ledger", "Personal balances with contacts", Icons.Filled.ReceiptLong),
    WalletTool("Markets", "Manually tracked investments and assets", Icons.Filled.ShowChart),
    WalletTool("Reports", "Income, expense and ledger summaries", Icons.Filled.PieChart),
    WalletTool("Settings", "Profile, currency and preferences", Icons.Filled.Tune)
)

@Composable
private fun GaGaWalletApp() {
    val context = LocalContext.current
    var signedInUser by remember { mutableStateOf(FirebaseClient.currentUser(context)) }
    if (signedInUser == null) {
        AuthGate(onAuthenticated = { signedInUser = it })
    } else {
        WalletShell(onSignedOut = { signedInUser = null })
    }
}

@Composable
private fun AuthGate(onAuthenticated: (FirebaseUser) -> Unit) {
    val context = LocalContext.current
    val configured = remember { FirebaseClient.isConfigured(context) }
    var createMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("GaGa Wallet", color = Aqua, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(18.dp))
        Text(if (createMode) "Create your account" else "Welcome back", color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Secure access to your personal finance records.", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp, bottom = 24.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; error = null },
            label = { Text("Email address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        if (!configured) {
            InfoCard("Firebase setup required", "Register the final Android application ID in Firebase project gaga-fintech and add app/google-services.json. Sign-in remains disabled until the native app configuration is installed.")
        }
        error?.let { Text(it, color = Color(0xFFFF8A8A), fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp)) }
        notice?.let { Text(it, color = Aqua, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp)) }
        Button(
            enabled = configured && !loading && email.isNotBlank() && password.isNotBlank(),
            onClick = {
                loading = true
                error = null
                val complete: (Result<FirebaseUser>) -> Unit = { result ->
                    loading = false
                    result.onSuccess(onAuthenticated).onFailure { error = it.message ?: "Authentication failed." }
                }
                if (createMode) FirebaseClient.createAccount(context, email, password, complete)
                else FirebaseClient.signIn(context, email, password, complete)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text(if (createMode) "Create account" else "Sign in")
        }
        TextButton(
            enabled = configured && !loading && email.isNotBlank(),
            onClick = {
                loading = true
                error = null
                FirebaseClient.sendPasswordReset(context, email) { result ->
                    loading = false
                    result.onSuccess { notice = "Password reset email requested." }
                        .onFailure { error = it.message ?: "Could not request password reset." }
                }
            }
        ) { Text("Forgot password?", color = Aqua) }
        TextButton(onClick = { createMode = !createMode; error = null; notice = null }) {
            Text(if (createMode) "Already have an account? Sign in" else "New here? Create an account", color = Muted)
        }
        Text("Your records are private to your signed-in account. No transfers or payments are enabled.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 20.dp))
    }
}

@Composable
private fun WalletShell(onSignedOut: () -> Unit) {
    val context = LocalContext.current
    val destinations = listOf(
        Destination("Home", Icons.Filled.Home),
        Destination("Activity", Icons.Filled.ReceiptLong),
        Destination("Wallet", Icons.Filled.AccountBalanceWallet),
        Destination("AI", Icons.Filled.AutoAwesome),
        Destination("More", Icons.Filled.MoreHoriz)
    )
    var selected by remember { mutableIntStateOf(0) }
    var selectedTool by remember { mutableStateOf<String?>(null) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
            Scaffold(
                containerColor = Navy,
                bottomBar = {
                    NavigationBar(containerColor = Panel) {
                        destinations.forEachIndexed { index, destination ->
                            NavigationBarItem(
                                selected = selected == index,
                                onClick = { selected = index; selectedTool = null },
                                icon = { Icon(destination.icon, contentDescription = destination.label) },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                when (selected) {
                    0 -> Dashboard(Modifier.padding(padding))
                    1 -> ActivityPage(Modifier.padding(padding))
                    2 -> WalletPage(Modifier.padding(padding))
                    3 -> AiPage(Modifier.padding(padding))
                    else -> {
                        if (selectedTool == null) {
                            MorePage(Modifier.padding(padding), onOpen = { selectedTool = it }, onSignOut = { FirebaseClient.signOut(context); onSignedOut() })
                        } else {
                            ToolPage(
                                title = selectedTool.orEmpty(),
                                modifier = Modifier.padding(padding),
                                onBack = { selectedTool = null }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Dashboard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Header()
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Your wallet", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("A clear view of your finances in one place.", color = Muted, fontSize = 14.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("TOTAL TRACKED BALANCE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("৳ 0.00", color = White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text("Preview only · no financial accounts connected", color = Muted, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip("Demo data")
                    StatusChip("Offline-ready foundation")
                }
            }
        }
        Text("Financial overview", color = White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard("Income", "৳ 0.00", Modifier.weight(1f))
            MetricCard("Expenses", "৳ 0.00", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard("Savings", "৳ 0.00", Modifier.weight(1f))
            MetricCard("Investments", "৳ 0.00", Modifier.weight(1f))
        }
        SectionTitle("Your tools")
        tools.take(4).forEach { ToolRow(it) {} }
        Text("Tracked values are not verified bank or mobile-wallet balances. Transfers and payments are not enabled.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Column {
            Text("GaGa Wallet", color = Aqua, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("Your personal finance space", color = Muted, fontSize = 12.sp)
        }
        Surface(color = PanelSoft, shape = CircleShape) {
            Text("G", color = Aqua, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
        }
    }
}

@Composable
private fun ActivityPage(modifier: Modifier = Modifier) {
    PageColumn(modifier) {
        PageHeading("Activity", "Transactions and account activity")
        InfoCard("No activity yet", "Your income and expense records will appear here after you sign in and connect your personal data.")
        StatusChip("No transactions loaded")
        Text("The app will distinguish manually recorded entries from verified provider transactions.", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun WalletPage(modifier: Modifier = Modifier) {
    PageColumn(modifier) {
        PageHeading("Wallets & accounts", "Your tracked accounts in one place")
        InfoCard("Bank accounts", "No bank account connected.")
        InfoCard("Mobile financial services", "bKash · Nagad · Rocket\nBalances are manual tracking only until verified provider integrations exist.")
        InfoCard("Cash and other assets", "Add and manage personal records after account sync is implemented.")
        StatusChip("No live provider connection")
    }
}

@Composable
private fun AiPage(modifier: Modifier = Modifier) {
    PageColumn(modifier) {
        PageHeading("AI insights", "Understand your spending patterns")
        InfoCard("Insights are not ready yet", "The supplied website currently uses local rule-based guidance. Native insights will be based on your own loaded records and clearly identified as estimates.")
        StatusChip("Waiting for your financial data")
        Text("No financial recommendations or predictions are generated from placeholder balances.", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun MorePage(modifier: Modifier = Modifier, onOpen: (String) -> Unit, onSignOut: () -> Unit) {
    Column(modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageHeading("Financial tools", "Manage your personal finance records")
        tools.forEach { tool -> ToolRow(tool) { onOpen(tool.title) } }
        Spacer(Modifier.height(4.dp))
        Text("All tools are personal tracking features. No regulated financial service is represented as active.", color = Muted, fontSize = 11.sp)
        Button(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) { Text("Sign out") }
    }
}

@Composable
private fun ToolPage(title: String, modifier: Modifier = Modifier, onBack: () -> Unit) {
    val tool = tools.firstOrNull { it.title == title }
    PageColumn(modifier) {
        TextButton(onClick = onBack) { Text("‹  All tools", color = Aqua) }
        PageHeading(title, tool?.detail ?: "GaGa Wallet tool")
        InfoCard("Setup pending", "This feature is being rebuilt as a native Android module. Your records will be loaded after secure Firebase sign-in and data access are configured.")
        StatusChip("Not connected")
        Text("No demo action will change your financial records or balances.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun PageColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoCard(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(detail, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun ToolRow(tool: WalletTool, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Surface(color = PanelSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
            Icon(tool.icon, contentDescription = null, tint = Aqua, modifier = Modifier.padding(10.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(tool.title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(tool.detail, color = Muted, fontSize = 11.sp)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = "Open ${tool.title}", tint = Muted)
    }
}

@Composable
private fun StatusChip(label: String) {
    Surface(color = PanelSoft, shape = RoundedCornerShape(50)) {
        Text(label, color = Aqua, fontSize = 10.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
    }
}
