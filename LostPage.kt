package com.example.project.ui.home

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.project.viewmodel.AuthState
import com.example.project.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseUser

@Composable
fun CreateAccount(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val authState by authViewModel.authState

    var fullname by remember { mutableStateOf("") }
    var employeeid by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phn by remember { mutableStateOf("") }
    var newpass by remember { mutableStateOf("") }
    var confirmpass by remember { mutableStateOf("") }
    val isEmailInvalid = email.isNotEmpty() && !email.contains("@gmail.com")
    var passwordvisible by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    val isPhonevalid = phn.length == 10 && phn.all { it.isDigit() }

    val hasSpecialChar = newpass.any { !it.isLetterOrDigit() }
    val hasUpperCase = newpass.any { it.isUpperCase() }
    val digitCount = newpass.count { it.isDigit() }
    val isLengthValid = newpass.length >= 7
    
    val isPasswordValid = hasSpecialChar && hasUpperCase && digitCount >= 2 && isLengthValid

    val isFormValid = fullname.isNotBlank() &&
            employeeid.isNotBlank() &&
            email.isNotBlank() && email.contains("@gmail.com") &&
            phn.isNotBlank() && isPhonevalid &&
            newpass.isNotBlank() && isPasswordValid &&
            confirmpass.isNotBlank() &&
            newpass == confirmpass

    // Handle Auth State changes
    LaunchedEffect(authState) {
        if(authState is AuthState.SignupSuccess){
            Toast.makeText(context, "Account Created Successfully", Toast.LENGTH_SHORT).show()
            navController.navigate("login") {
                popUpTo("createAccount") { inclusive = true }
            }
        } else if (authState is AuthState.Error) {
             Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("CREATE ACCOUNT", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = fullname,
            onValueChange = { fullname = it },
            label = { Text("Full Name *") },
            isError = submitted && fullname.isBlank(),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = employeeid,
            onValueChange = { employeeid = it },
            label = { Text("Employee ID *") },
            isError = submitted && employeeid.isBlank(),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email *") },
            isError = submitted && (email.isBlank() || isEmailInvalid),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = phn,
            onValueChange = { phn = it },
            label = { Text("Phone Number *") },
            isError = submitted && (phn.isBlank() || (phn.isNotEmpty() && phn.length != 10)),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = newpass,
            onValueChange = { newpass = it },
            label = { Text("New Password *") },
            isError = submitted && (newpass.isBlank() || !isPasswordValid),
            supportingText = {
                if (submitted && !isPasswordValid) {
                    Text("Min 7 chars, 1 uppercase, 1 special char, 2 digits", color = Color.Red)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black),
            singleLine = true,
            visualTransformation = if (passwordvisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordvisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { passwordvisible = !passwordvisible }) {
                    Icon(imageVector = image, contentDescription = if (passwordvisible) "Hide Password" else "Show Password")
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmpass,
            onValueChange = { confirmpass = it },
            label = { Text("Confirm Password *") },
            isError = submitted && (confirmpass.isBlank() || newpass != confirmpass),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black),
            singleLine = true,
            visualTransformation = if (passwordvisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordvisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { passwordvisible = !passwordvisible }) {
                    Icon(imageVector = image, contentDescription = if (passwordvisible) "Hide Password" else "Show Password")
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (authState is AuthState.Loading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    submitted = true
                    if (isFormValid) {
                        authViewModel.signup(fullname,email,newpass,phn,employeeid)
                    } else {
                        val errorMsg = if (!isPasswordValid) {
                            "Password must be at least 7 chars long, have 1 uppercase, 1 special char, and 2 digits."
                        } else {
                            "Please check the form for errors"
                        }
                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirm", fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
