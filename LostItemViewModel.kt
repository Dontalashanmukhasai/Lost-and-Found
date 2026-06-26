package com.example.project.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.NavHostController

@Composable
fun ForgotPassword(navController: NavHostController)
{
    var username by remember { mutableStateOf("") }
    var newpass by remember { mutableStateOf("") }
    var confirmpass by remember { mutableStateOf("") }
    var passwordvisible by remember { mutableStateOf(false) }
    var isEmialInvalid = username.isNotEmpty() && !username.contains("@gmail.com")

    val isFormValid = username.isNotBlank() && newpass.isNotBlank() && confirmpass.isNotBlank() && newpass == confirmpass
    val hasUppercase = newpass.any { it.isUpperCase() }
    val hasTwoDigits = newpass.count { it.isDigit() } >= 2
    val hasTwoSpecialChars = newpass.count { !it.isLetterOrDigit() } >= 2
    val isLengthValid = newpass.length >= 10

    val isPasswordValid = hasUppercase && hasTwoDigits && hasTwoSpecialChars && isLengthValid


    Column(modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        Text("FORGOT PASSWORD", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            isError =  isEmialInvalid,
            label = {Text("Enter username/email", fontSize = 20.sp)}
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = newpass,
            onValueChange = { newpass = it },
            label = {Text("New Password", fontSize = 20.sp)},
            visualTransformation = if(passwordvisible){
                VisualTransformation.None
            }else{
                PasswordVisualTransformation()
            },
            trailingIcon = {
                val image = if(passwordvisible){
                    androidx.compose.material.icons.Icons.Filled.Visibility
                }
                else{
                    androidx.compose.material.icons.Icons.Filled.VisibilityOff
                }
                IconButton(onClick = { passwordvisible = !passwordvisible }) {
                    Icon(imageVector = image, contentDescription = if(passwordvisible) "Hide Password" else "Show Password")
                }
            }
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = confirmpass,
            onValueChange = { confirmpass = it },
            label = {Text("Confirm password", fontSize = 20.sp)},
            visualTransformation = if(passwordvisible){
                VisualTransformation.None
            }else{
                PasswordVisualTransformation()
            },
            trailingIcon = {
                val image = if(passwordvisible){
                    androidx.compose.material.icons.Icons.Filled.Visibility
                }
                else{
                    androidx.compose.material.icons.Icons.Filled.VisibilityOff
                }
                IconButton(onClick = { passwordvisible = !passwordvisible }) {
                    Icon(imageVector = image, contentDescription = if(passwordvisible) "Hide Password" else "Show Password")
                }
            }
        )

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {navController.navigate("login")}
        ) { Text("Confirm", fontSize = 20.sp) }

        Spacer(modifier = Modifier.height(20.dp))

    }
}