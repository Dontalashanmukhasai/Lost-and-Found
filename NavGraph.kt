package com.example.project.ui.home

import android.icu.text.SimpleDateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.project.viewmodel.AuthViewModel
import com.example.project.R
import com.example.project.data.model.Notification
import com.example.project.viewmodel.FoundItemViewModel
import com.example.project.viewmodel.LostItemViewModel
import com.example.project.viewmodel.NotificationViewModel
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel(),
    lostItemViewModel: LostItemViewModel = viewModel(),
    foundItemViewModel: FoundItemViewModel = viewModel(),
    notificationViewModel: NotificationViewModel = viewModel()
) {
    var isDarkMode by remember { mutableStateOf(false) }
    var showNotificationSheet by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val user by authViewModel.userState
    
    val lostItems by lostItemViewModel.lostItems.collectAsState()
    val foundItems by foundItemViewModel.foundItems.collectAsState()
    val notifications by notificationViewModel.notifications.collectAsState()
    val unreadCount = notifications.count { !it.isRead }

    val todayDate = SimpleDateFormat("d/M/yyyy", Locale.getDefault()).format(Date())
    
    val lostToday = lostItems.count { it.date.startsWith(todayDate) }
    val foundToday = foundItems.count { it.date.startsWith(todayDate) }
    val totalItems = lostItems.size + foundItems.size

    if (showNotificationSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            NotificationSheetContent(
                notifications = notifications,
                onNotificationClick = { notification ->
                    notificationViewModel.markAsRead(notification.id)
                    showNotificationSheet = false
                    if (notification.itemType == "Lost") {
                        navController.navigate("lostItemsPage")
                    } else {
                        navController.navigate("foundItemsPage")
                    }
                }
            )
        }
    }

    MaterialTheme(
        colorScheme = if (isDarkMode) darkColorScheme() else lightColorScheme()
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    ProfileDrawerContent(navController, authViewModel)
                }
            }
        ) {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text("Lost&Found", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = "Profile",
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { isDarkMode = !isDarkMode }) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Dark Mode"
                                )
                            }
                            IconButton(onClick = { showNotificationSheet = true }) {
                                BadgedBox(
                                    badge = {
                                        if (unreadCount > 0) {
                                            Badge {
                                                Text("$unreadCount")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = "Notifications",
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = true,
                            onClick = { /* Stay on Home */ },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { navController.navigate("lostItemsPage") },
                            icon = { Icon(Icons.Default.Search, contentDescription = "Lost Items") },
                            label = { Text("Lost Items") }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { navController.navigate("foundItemsPage") },
                            icon = { Icon(Icons.Default.AddCircle, contentDescription = "Found Items") },
                            label = { Text("Found Items") }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { scope.launch { drawerState.open() } },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                            label = { Text("Profile") }
                        )
                    }
                }
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        BannerSection()
                    }
                    item {
                        GreetingSection(name = user?.fullName ?: "Guest")
                    }
                    item {
                        SearchBarSection()
                    }
                    item {
                        ActionButtonsSection(navController)
                    }
                    item {
                        StatsSection(lostToday, foundToday, totalItems)
                    }
                    item {
                        RecentItemsSection(lostItems.take(5))
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationSheetContent(
    notifications: List<Notification>,
    onNotificationClick: (Notification) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .heightIn(max = 500.dp)
    ) {
        Text(
            text = "Notifications",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                Text("No notifications yet", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notifications) { notification ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNotificationClick(notification) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (notification.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (notification.itemType == "Lost") Icons.Default.Info else Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(notification.title, fontWeight = FontWeight.Bold)
                                Text(notification.message, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(notification.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}


@Composable
fun BannerSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.image),
            contentDescription = "Banner Image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun GreetingSection(name: String) {
    Text(
        text = "Welcome, $name!",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun SearchBarSection() {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search lost items...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun ActionButtonsSection(navController: NavHostController) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionButton(
            icon = Icons.Default.Info, 
            label = "Report Lost Item",
            onClick = { navController.navigate("lostPage") }
        )
        ActionButton(
            icon = Icons.Default.Lightbulb, 
            label = "Report Found Item",
            onClick = { navController.navigate("foundPage") }
        )
    }
}

@Composable
fun ActionButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun StatsSection(lostToday: Int, foundToday: Int, total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("App Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Lost Today", style = MaterialTheme.typography.bodySmall)
                    Text("$lostToday", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Found Today", style = MaterialTheme.typography.bodySmall)
                    Text("$foundToday", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Total Items", style = MaterialTheme.typography.bodySmall)
                    Text("$total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RecentItemsSection(items: List<com.example.project.data.model.LostItem>) {
    Column {
        Text("Recent Lost Items", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        if (items.isEmpty()) {
            Text("No recent items", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items) { item ->
                    RecentItemCard(item)
                }
            }
        }
    }
}

@Composable
fun RecentItemCard(item: com.example.project.data.model.LostItem) {
    Card(
        modifier = Modifier.size(width = 160.dp, height = 100.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.Center) {
            Text(item.name, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(item.category, style = MaterialTheme.typography.bodySmall)
            Text(item.location, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
    }
}
