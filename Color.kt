package com.example.project.ui.home

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.project.R
import com.example.project.viewmodel.AuthState
import com.example.project.viewmodel.AuthViewModel

@Composable
fun LoginPage(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val authState by authViewModel.authState

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var passwordvisible by remember { mutableStateOf(false) }
    val isEmailInvalid = email.isNotEmpty() && !email.contains("@gmail.com")

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Authenticated -> {
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Lost & Found", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.Black)

        Spacer(modifier = Modifier.height(10.dp))

        Image(
            painter = painterResource(id = R.drawable.iconim),
            contentDescription = "Banner Image",
            modifier = Modifier.size(200.dp, 150.dp),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email *") },
            isError = submitted && email.isBlank() || isEmailInvalid,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password *") },
            isError = submitted && password.isBlank(),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black),
            singleLine = true,
            visualTransformation = if(passwordvisible){
                VisualTransformation.None
            }else{
                PasswordVisualTransformation()
            },
            trailingIcon = {
                val image = if(passwordvisible){
                    Icons.Filled.Visibility
                }
                else{
                    Icons.Filled.VisibilityOff
                }
                IconButton(onClick = { passwordvisible = !passwordvisible }) {
                    Icon(imageVector = image, contentDescription = if(passwordvisible) "Hide Password" else "Show Password")
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (authState is AuthState.Loading) {
            CircularProgressIndicator(color = colorResource(id = R.color.Yellow))
        } else {
            Button(
                onClick = {
                    submitted = true
                    if (email.isNotBlank() && password.isNotBlank() && !isEmailInvalid) {
                        authViewModel.login(email, password)
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.Yellow)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Login", fontSize = 18.sp, color = Color.Black)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                "Forgot Password",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.navigate("forgotPassword") }
            )
            Text(
                "Create Account",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.navigate("createAccount") }
            )
        }
    }
}
