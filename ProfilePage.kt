package com.example.project.ui.home

import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.project.data.model.FoundItem
import com.example.project.data.model.User
import com.example.project.viewmodel.AuthViewModel
import com.example.project.viewmodel.FoundItemViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoundItemsPage(
    navController: NavHostController,
    viewModel: FoundItemViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val foundItems by viewModel.foundItems.collectAsState()
    var selectedItemForClaim by remember { mutableStateOf<FoundItem?>(null) }
    
    val reporterDetails by viewModel.reporterDetails
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Found Items List", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = Color.White
    ) { padding ->
        if (foundItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No found items reported yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp, top = 8.dp)
            ) {
                items(foundItems) { item ->
                    FoundItemCard(
                        item = item,
                        onClaimClick = {
                            selectedItemForClaim = item
                            viewModel.fetchReporterDetails(item.reporterId)
                        }
                    )
                }
            }
        }

        // Show claim details dialog
        if (selectedItemForClaim != null) {
            AlertDialog(
                onDismissRequest = { 
                    selectedItemForClaim = null
                    viewModel.clearReporterDetails()
                },
                title = { Text("Claim Item") },
                text = {
                    Column {
                        Text("To claim this item, please contact the person who found it:")
                        Spacer(modifier = Modifier.height(16.dp))
                        if (reporterDetails != null) {
                            Text("Name: ${reporterDetails?.fullName}", fontWeight = FontWeight.Bold)
                            Text("Phone: ${reporterDetails?.phone}")
                            Text("Email: ${reporterDetails?.email}")
                        } else {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        // Only enable 'Returned' button for the person who posted the item
                        if (selectedItemForClaim?.status != "Returned" && selectedItemForClaim?.reporterId == currentUserId) {
                            Button(
                                onClick = {
                                    viewModel.updateItemStatus(selectedItemForClaim!!.id, "Returned")
                                    selectedItemForClaim = null
                                    viewModel.clearReporterDetails()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Returned", color = Color.White)
                            }
                        }
                        TextButton(onClick = { 
                            selectedItemForClaim = null
                            viewModel.clearReporterDetails()
                        }) {
                            Text("Close")
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun FoundItemCard(item: FoundItem, onClaimClick: () -> Unit) {
    val itemImageByteArray = remember(item.imageUrl) {
        if (item.imageUrl.isNotEmpty()) {
            try {
                Base64.decode(item.imageUrl, Base64.DEFAULT)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    val profileImageByteArray = remember(item.reporterProfilePic) {
        if (item.reporterProfilePic.isNotEmpty()) {
            try {
                Base64.decode(item.reporterProfilePic, Base64.DEFAULT)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Reporter Profile Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (profileImageByteArray != null) {
                    Image(
                        painter = rememberAsyncImagePainter(profileImageByteArray),
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.reporterName.ifEmpty { "Anonymous" },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    color = if (item.status == "Returned") Color(0xFF4CAF50) else Color(0xFFCDDC39),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = item.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            if (itemImageByteArray != null) {
                Image(
                    painter = rememberAsyncImagePainter(itemImageByteArray),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Category: ${item.category}", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text(text = item.date, color = Color.Gray, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(text = "Location: ${item.location}", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(text = item.description, color = Color.DarkGray, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onClaimClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                enabled = item.status != "Returned"
            ) {
                Text(if (item.status == "Returned") "Item Returned" else "Claim Item")
            }
        }
    }
}
