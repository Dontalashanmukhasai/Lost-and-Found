package com.example.project.ui.home

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.icu.util.Calendar
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.project.viewmodel.AuthViewModel
import com.example.project.viewmodel.LostItemUiState
import com.example.project.viewmodel.LostItemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostPage(
    navController: NavHostController,
    viewModel: LostItemViewModel = viewModel(), // special funtion that ensures if you rotate phone the data doesnt reset
    authViewModel: AuthViewModel = viewModel() // identifies who currently logged in
) {
    var itemName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Select Category") }
    var otherCategory by remember { mutableStateOf("") }
    var locationLost by remember { mutableStateOf("") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var dateLost by remember { mutableStateOf("Select Date") }
    var timeLost by remember { mutableStateOf("Select Time") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    
    var submitted by remember { mutableStateOf(false) }

    val categories = listOf("Electronics", "ID Card", "Wallet", "Bag", "Other")
    val calendar = Calendar.getInstance()
    val context = LocalContext.current
    val uiState by viewModel.uiState  // it hold the status of the report loading/success
    val user by authViewModel.userState // it fetches profile info of the person who is currently logged in


    LaunchedEffect(uiState) {
        when (uiState) {
            is LostItemUiState.Success -> {
                Toast.makeText(context, "Lost item reported successfully!", Toast.LENGTH_SHORT).show()
                viewModel.resetState()
                navController.popBackStack()
            }
            is LostItemUiState.Error -> {
                Toast.makeText(context, (uiState as LostItemUiState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    val isFormValid = itemName.isNotBlank() &&
            description.isNotBlank() &&
            locationLost.isNotBlank() &&
            selectedCategory != "Select Category" &&
            (if (selectedCategory == "Other") otherCategory.isNotBlank() else true) &&
            dateLost != "Select Date" &&
            timeLost != "Select Time"

    val datePicker = DatePickerDialog(
        context,
        { _, year, month, day -> dateLost = "$day/${month + 1}/$year" },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.maxDate = calendar.timeInMillis
    }

    val timePicker = TimePickerDialog(
        context,
        { _, hour, minute -> timeLost = String.format("%02d:%02d", hour, minute) },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            background = Color.White,
            surface = Color.White,
            onBackground = Color.Black,
            onSurface = Color.Black
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Report Lost Item",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color.Black,
                        navigationIconContentColor = Color.Black
                    )
                )
            },
            containerColor = Color.White
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 20.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("Item Name *") },
                    isError = submitted && itemName.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.Black),
                    singleLine = true,
                    enabled = uiState !is LostItemUiState.Loading
                )

                // CATEGORY DROPDOWN
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded && uiState !is LostItemUiState.Loading,
                    onExpandedChange = { if(uiState !is LostItemUiState.Loading) categoryExpanded = !categoryExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category *") },
                        isError = submitted && selectedCategory == "Select Category",
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        textStyle = TextStyle(color = Color.Black),
                        enabled = uiState !is LostItemUiState.Loading
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach {
                            DropdownMenuItem(
                                text = { Text(it) },
                                onClick = {
                                    selectedCategory = it
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                if (selectedCategory == "Other") {
                    OutlinedTextField(
                        value = otherCategory,
                        onValueChange = { otherCategory = it },
                        label = { Text("Specify Category *") },
                        isError = submitted && otherCategory.isBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(color = Color.Black),
                        singleLine = true,
                        enabled = uiState !is LostItemUiState.Loading
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description *") },
                    isError = submitted && description.isBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    minLines = 3,
                    textStyle = TextStyle(color = Color.Black),
                    enabled = uiState !is LostItemUiState.Loading
                )

                OutlinedTextField(
                    value = locationLost,
                    onValueChange = { locationLost = it },
                    label = { Text("Location Lost *") },
                    isError = submitted && locationLost.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.Black),
                    singleLine = true,
                    enabled = uiState !is LostItemUiState.Loading
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { datePicker.show() },
                        modifier = Modifier.weight(1f),
                        enabled = uiState !is LostItemUiState.Loading
                    ) {
                        Text(dateLost + if(dateLost == "Select Date") " *" else "")
                    }
                    OutlinedButton(
                        onClick = { timePicker.show() },
                        modifier = Modifier.weight(1f),
                        enabled = uiState !is LostItemUiState.Loading
                    ) {
                        Text(timeLost + if(timeLost == "Select Time") " *" else "")
                    }
                }
                
                Spacer(modifier = Modifier.height(5.dp))

                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = "Selected Image",
                        modifier = Modifier
                            .size(150.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState !is LostItemUiState.Loading
                ) {
                    Text((if (imageUri == null) "Upload Image" else "Change Image"))
                }

                if (uiState is LostItemUiState.Loading) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        onClick = { 
                            submitted = true
                            if (isFormValid) {
                                viewModel.reportLostItem(
                                    context = context,
                                    name = itemName,
                                    description = description,
                                    category = if (selectedCategory == "Other") otherCategory else selectedCategory,
                                    location = locationLost,
                                    date = "$dateLost $timeLost",
                                    imageUri = imageUri,
                                    reporterName = user?.fullName ?: "Anonymous"
                                )
                            } else {
                                Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Submit", fontSize = 18.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
