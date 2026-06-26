package com.example.project.ui.home

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.icu.util.Calendar
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import com.example.project.viewmodel.FoundItemUiState
import com.example.project.viewmodel.FoundItemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoundPage(
    navController: NavHostController,
    viewModel: FoundItemViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    var itemName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Select Category") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var otherCategory by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var dateFound by remember { mutableStateOf("Select Date") }
    var timeFound by remember { mutableStateOf("Select Time") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    
    var submitted by remember { mutableStateOf(false) }

    val categories = listOf("Electronics", "ID Card", "Wallet", "Bag", "Other")
    val calendar = Calendar.getInstance()
    val context = LocalContext.current
    val uiState by viewModel.uiState
    val user by authViewModel.userState

    LaunchedEffect(uiState) {
        when (uiState) {
            is FoundItemUiState.Success -> {
                Toast.makeText(context, "Found item reported successfully!", Toast.LENGTH_SHORT).show()
                viewModel.resetState()
                navController.popBackStack()
            }
            is FoundItemUiState.Error -> {
                Toast.makeText(context, (uiState as FoundItemUiState.Error).message, Toast.LENGTH_LONG).show()
            }
            else -> {}
        }
    }

    val isFormValid = itemName.isNotBlank() &&
            description.isNotBlank() &&
            location.isNotBlank() &&
            selectedCategory != "Select Category" &&
            (if (selectedCategory == "Other") otherCategory.isNotBlank() else true) &&
            dateFound != "Select Date" &&
            timeFound != "Select Time" &&
            imageUri != null

    val datePicker = DatePickerDialog(
        context,
        { _, year, month, day -> dateFound = "$day/${month + 1}/$year" },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.maxDate = calendar.timeInMillis
    }

    val timePicker = TimePickerDialog(
        context,
        { _, hour, minute ->
            timeFound = String.format("%02d:%02d", hour, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        false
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
            onSurface = Color.Black,
            error = Color.Red
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Report Found Item",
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
                    enabled = uiState !is FoundItemUiState.Loading
                )

                // CATEGORY DROPDOWN
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded && uiState !is FoundItemUiState.Loading,
                    onExpandedChange = { if(uiState !is FoundItemUiState.Loading) categoryExpanded = !categoryExpanded },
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
                        enabled = uiState !is FoundItemUiState.Loading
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
                        enabled = uiState !is FoundItemUiState.Loading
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
                    enabled = uiState !is FoundItemUiState.Loading
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location Found *") },
                    isError = submitted && location.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.Black),
                    singleLine = true,
                    enabled = uiState !is FoundItemUiState.Loading
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { datePicker.show() },
                        modifier = Modifier.weight(1f),
                        border = if (submitted && dateFound == "Select Date") BorderStroke(1.dp, Color.Red) else ButtonDefaults.outlinedButtonBorder,
                        enabled = uiState !is FoundItemUiState.Loading
                    ) {
                        Text(dateFound, color = if (submitted && dateFound == "Select Date") Color.Red else MaterialTheme.colorScheme.primary)
                    }
                    OutlinedButton(
                        onClick = { timePicker.show() },
                        modifier = Modifier.weight(1f),
                        border = if (submitted && timeFound == "Select Time") BorderStroke(1.dp, Color.Red) else ButtonDefaults.outlinedButtonBorder,
                        enabled = uiState !is FoundItemUiState.Loading
                    ) {
                        Text(timeFound, color = if (submitted && timeFound == "Select Time") Color.Red else MaterialTheme.colorScheme.primary)
                    }
                }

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
                    border = if (submitted && imageUri == null) BorderStroke(1.dp, Color.Red) else ButtonDefaults.outlinedButtonBorder,
                    enabled = uiState !is FoundItemUiState.Loading
                ) {
                    Text(
                        if (imageUri == null) "Upload Image *" else "Change Image",
                        color = if (submitted && imageUri == null) Color.Red else MaterialTheme.colorScheme.primary
                    )
                }

                if (uiState is FoundItemUiState.Loading) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        onClick = { 
                            submitted = true
                            if (isFormValid) {
                                val reporterName = user?.fullName ?: "Anonymous"
                                val reporterPic = user?.profilePic ?: ""
                                viewModel.reportFoundItem(
                                    context = context,
                                    name = itemName,
                                    description = description,
                                    category = if (selectedCategory == "Other") otherCategory else selectedCategory,
                                    location = location,
                                    date = "$dateFound $timeFound",
                                    imageUri = imageUri,
                                    reporterName = reporterName,
                                    reporterProfilePic = reporterPic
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
