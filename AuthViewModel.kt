package com.example.project.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.project.viewmodel.AuthViewModel

@Composable
fun ProfileDrawerContent(
    navController: NavHostController,
    viewModel: AuthViewModel = viewModel()
) {
    val user by viewModel.userState

    LaunchedEffect(Unit) {
        viewModel.checkCurrentUser()
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = user?.fullName?:"",
            style = MaterialTheme.typography.headlineSmall, 
//            fontWeight = FontWeight.Bold
        )
        Text(
            text = user?.email ?: "",
            fontSize = 18.sp,
            style = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.height(8.dp))


        HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

        Column(
            modifier = Modifier.offset(-70.dp,0.dp)
        ) {
            if (user?.employeeId?.isNotEmpty() == true) {
                Text(
                    text = "Employee ID: ${user?.employeeId}",
                    fontSize = 20.sp,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (user?.phone?.isNotEmpty() == true) {
                Text(
                    text = "Phone: ${user?.phone}", fontSize = 20.sp,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }



        Spacer(modifier = Modifier.weight(1F))

        Button(
            onClick = {
                viewModel.signout()
                navController.navigate("login") {
                    popUpTo("home") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Logout")
        }
    }
}
