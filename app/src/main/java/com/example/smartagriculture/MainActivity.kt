package com.example.smartagriculture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartagriculture.ui.theme.SMARTAGRICULTURETheme
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth

enum class AppScreen {
    SPLASH,
    ONBOARDING,
    LOGIN,
    REGISTER,
    DASHBOARD
}

enum class BottomNavTab(val title: String, val icon: ImageVector) {
    HOME("Beranda", Icons.Default.Home),
    HISTORY("Riwayat", Icons.Default.History),
    NOTIFICATIONS("Notifikasi", Icons.Default.Notifications),
    PROFILE("Profil", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (FirebaseApp.getApps(this).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setApiKey("AIzaSyBnFxRyHiQERuzZZHjwcSikfiZRwcW7nqI")
                .setDatabaseUrl("https://smartgarden-e5ce8-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .setApplicationId("1:smartgarden:android:app")
                .build()
            FirebaseApp.initializeApp(this, options)
        }

        setContent {
            var isDarkMode by remember { mutableStateOf(false) }

            SMARTAGRICULTURETheme(darkTheme = isDarkMode) {
                var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
                val authViewModel: AuthViewModel = viewModel()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        AppScreen.SPLASH -> {
                            SplashScreen(
                                onSplashFinished = { isLoggedIn ->
                                    currentScreen = if (isLoggedIn) AppScreen.DASHBOARD else AppScreen.ONBOARDING
                                }
                            )
                        }
                        AppScreen.ONBOARDING -> {
                            OnboardingScreen(
                                onFinished = {
                                    currentScreen = AppScreen.LOGIN
                                }
                            )
                        }
                        AppScreen.LOGIN -> {
                            LoginScreen(
                                onLoginSuccess = {
                                    currentScreen = AppScreen.DASHBOARD
                                },
                                onNavigateToRegister = {
                                    currentScreen = AppScreen.REGISTER
                                }
                            )
                        }
                        AppScreen.REGISTER -> {
                            RegisterScreen(
                                onRegisterSuccess = {
                                    currentScreen = AppScreen.DASHBOARD
                                },
                                onNavigateToLogin = {
                                    currentScreen = AppScreen.LOGIN
                                }
                            )
                        }
                        AppScreen.DASHBOARD -> {
                            val viewModel: SmartAgricultureViewModel = viewModel()
                            MainDashboardContainer(
                                viewModel = viewModel,
                                isDarkMode = isDarkMode,
                                onDarkModeChanged = { isDarkMode = it },
                                onLogout = {
                                    authViewModel.logout()
                                    currentScreen = AppScreen.LOGIN
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainDashboardContainer(
    viewModel: SmartAgricultureViewModel,
    isDarkMode: Boolean,
    onDarkModeChanged: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(BottomNavTab.HOME) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                BottomNavTab.entries.forEach { tab ->
                    NavigationBarItem(
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title, fontSize = 11.sp) },
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                BottomNavTab.HOME -> HomeScreen(viewModel = viewModel)
                BottomNavTab.HISTORY -> HistoryScreen(viewModel = viewModel)
                BottomNavTab.NOTIFICATIONS -> NotificationsScreen(viewModel = viewModel)
                BottomNavTab.PROFILE -> ProfileScreen(
                    isDarkMode = isDarkMode,
                    onDarkModeChanged = onDarkModeChanged,
                    onLogout = onLogout
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: SmartAgricultureViewModel) {
    val kelembapan by viewModel.kelembapan.collectAsState()
    val asap by viewModel.asap.collectAsState()
    val daruratKebakaran by viewModel.daruratKebakaran.collectAsState()
    val pompaAktif by viewModel.pompaAktif.collectAsState()
    val manualPompa by viewModel.manualPompa.collectAsState()
    val otomatisAktif by viewModel.otomatisAktif.collectAsState()
    val batasSiram by viewModel.batasSiram.collectAsState()
    val batasStop by viewModel.batasStop.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()

    var localBatasSiram by remember(batasSiram) { mutableFloatStateOf(batasSiram.toFloat()) }
    var localBatasStop by remember(batasStop) { mutableFloatStateOf(batasStop.toFloat()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text("Smart Agriculture", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) Color(0xFF4CAF50) else Color(0xFFE53935))
                        )
                        Text(
                            text = if (isConnected) "Terhubung ke Firebase" else "Menghubungkan...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if ((daruratKebakaran == 1) || (asap > 2000)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Bahaya",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⚠️ BAHAYA KEBAKARAN!",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Kadar Asap tinggi terdeteksi ($asap). Buzzer aktif!",
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Text(
            text = "📊 Monitoring Sensor Real-time",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text("Kelembapan", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = "$kelembapan%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val statusTanah = when {
                        kelembapan < batasSiram -> "Tanah Kering (Perlu Siram)"
                        kelembapan >= batasStop -> "Tanah Basah (Cukup)"
                        else -> "Normal / Aman"
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = statusTanah,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Cloud, contentDescription = null, tint = if (asap > 2000) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                        Text("Kadar Asap", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = asap.toString(),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (asap > 2000) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = (if (asap > 2000) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (asap > 2000) "Bahaya / Asap Pekat" else "Udara Aman",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (asap > 2000) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (pompaAktif == 1) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (pompaAktif == 1) MaterialTheme.colorScheme.primary else Color.Gray),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text("Status Pompa Air", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (pompaAktif == 1) "Pompa sedang NYALA 💧" else "Pompa sedang MATI 🛑",
                            fontSize = 14.sp,
                            color = if (pompaAktif == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "🎛️ Kontrol & Pengaturan Sistem",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // 1. Mode Operasi (Otomatis vs Manual)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("Mode Operasi Sistem", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (otomatisAktif == 1) "Mode: Otomatis (Irigasi berdasarkan sensor)" else "Mode: Manual (Kontrol pompa mandiri)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Switch(
                    checked = otomatisAktif == 1,
                    onCheckedChange = { isOtomatis ->
                        if (isOtomatis) {
                            viewModel.setOtomatisAktif(1)
                            viewModel.setManualPompa(0)
                        } else {
                            viewModel.setOtomatisAktif(0)
                        }
                    }
                )
            }
        }

        // 2. Tombol ON/OFF Pompa Manual
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Kontrol Pompa Manual", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (otomatisAktif == 0) (if (manualPompa == 1) "Pompa menyala secara manual" else "Pompa mati") else "Mengaktifkan tombol ini akan otomatis beralih ke Mode Manual",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = manualPompa == 1,
                        enabled = true,
                        onCheckedChange = { checked ->
                            viewModel.setOtomatisAktif(0)
                            viewModel.setManualPompa(if (checked) 1 else 0)
                        }
                    )
                }
            }
        }

        // 3. Pengaturan Batas Kelembapan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text("⚙️ Pengaturan Batas Kelembapan (Mode Otomatis)", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Batas Mulai Siram (Bawah)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("${localBatasSiram.toInt()}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = localBatasSiram,
                        onValueChange = { localBatasSiram = it },
                        onValueChangeFinished = {
                            viewModel.setBatasSiram(localBatasSiram.toInt())
                        },
                        valueRange = 0f..100f,
                        steps = 100
                    )
                    Text(
                        "Pompa otomatis menyala jika kelembapan tanah di bawah ${localBatasSiram.toInt()}%",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Batas Stop Siram (Atas)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("${localBatasStop.toInt()}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = localBatasStop,
                        onValueChange = { localBatasStop = it },
                        onValueChangeFinished = {
                            viewModel.setBatasStop(localBatasStop.toInt())
                        },
                        valueRange = 0f..100f,
                        steps = 100
                    )
                    Text(
                        "Pompa otomatis berhenti jika kelembapan tanah mencapai atau di atas ${localBatasStop.toInt()}%",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(viewModel: SmartAgricultureViewModel) {
    val kelembapan by viewModel.kelembapan.collectAsState()
    val asap by viewModel.asap.collectAsState()
    val pompaAktif by viewModel.pompaAktif.collectAsState()

    val historyItems = listOf(
        Triple("Kelembapan Tanah", "$kelembapan% (Real-time terkini)", "Baru saja"),
        Triple("Kadar Asap MQ-2", "$asap ppm", "Baru saja"),
        Triple("Status Pompa Air", if (pompaAktif == 1) "NYALA 💧" else "MATI 🛑", "Status Terkini"),
        Triple("Irigasi Otomatis", "Sistem memeriksa batas kelembapan", "10 menit lalu"),
        Triple("Pemeriksaan Sensor", "Kadar udara dalam batas aman", "30 menit lalu")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "📈 Riwayat & Log Aktivitas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Catatan aktivitas sensor dan sistem irigasi kebun pintar.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(historyItems) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.first, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = item.second, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = item.third,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(viewModel: SmartAgricultureViewModel) {
    val asap by viewModel.asap.collectAsState()
    val daruratKebakaran by viewModel.daruratKebakaran.collectAsState()

    val notifications = mutableListOf<Pair<String, String>>()
    if (daruratKebakaran == 1 || asap > 2000) {
        notifications.add("⚠️ BAHAYA KEBAKARAN!" to "Kadar asap tinggi terdeteksi ($asap). Buzzer alarm aktif di area kebun.")
    }
    notifications.add("🌱 Sistem Berjalan Normal" to "Sensor kelembapan tanah aktif dan memantau kondisi tanaman secara berkala.")
    notifications.add("💧 Status Pompa Terkini" to "Sistem irigasi siap merespons kebutuhan air tanaman.")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "🔔 Notifikasi & Peringatan",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Pemberitahuan penting seputar keamanan dan kesehatan kebun.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(notifications) { notif ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.first.contains("BAHAYA")) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (notif.first.contains("BAHAYA")) Icons.Default.Warning else Icons.Default.Notifications,
                            contentDescription = null,
                            tint = if (notif.first.contains("BAHAYA")) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notif.first,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (notif.first.contains("BAHAYA")) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = notif.second,
                                fontSize = 13.sp,
                                color = if (notif.first.contains("BAHAYA")) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    isDarkMode: Boolean,
    onDarkModeChanged: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    val currentUser = FirebaseAuth.getInstance().currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(50.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = currentUser?.email ?: "Pengguna Tamu (Guest)",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (currentUser?.isAnonymous == true) "Akun Tamu IoT" else "Petani / Pengelola Kebun",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Dark Mode Toggle Card (styled like pump switch)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isDarkMode) MaterialTheme.colorScheme.primary else Color.Gray),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text("Mode Gelap (Dark Mode)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isDarkMode) "Tema Gelap Aktif 🌙" else "Tema Terang Aktif ☀️",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onDarkModeChanged
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("ℹ️ Informasi Aplikasi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Versi Aplikasi", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("1.0.0", fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mikrokontroler", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("ESP32 IoT", fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Database", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Firebase Realtime DB", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(imageVector = Icons.Default.PowerSettingsNew, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keluar (Logout)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
