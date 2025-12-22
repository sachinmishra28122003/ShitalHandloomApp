package com.example.shitalhandloom

import android.content.Context
import android.content.Intent
// Removed: import android.media.Image // Incorrect import
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image // Corrected: Uncommented the right Image import
import androidx.compose.foundation.clickable // Corrected: Uncommented the right clickable import
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
// Removed: import androidx.compose.material3.TextField // Not used, OutlinedTextField is preferred
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
// Removed: import androidx.compose.ui.semantics.Role.Companion.Image // Incorrect import
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.startActivity
import com.example.shitalhandloom.ui.theme.ShitalHandloomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShitalHandloomTheme {
                // Using Scaffold for better structure, although not strictly necessary for just a Column
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LoginScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// Removed the unused Greeting Composable

@Composable
fun LoginScreen(modifier: Modifier = Modifier) {
    // State variables
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current

    // Main layout
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo Image
        // This composable is now correctly imported and used
        Image(
            painter = painterResource(id = R.drawable.shitalhandloom), // Make sure this drawable exists!
            contentDescription = "Shital Handloom Logo",
            modifier = Modifier
                .size(150.dp)
                .padding(bottom = 24.dp)
        )
        //

        // Email TextField
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        // Password TextField
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        // Login Button
        Button(
            onClick = {
                // Handle login logic here
                if(email.toString() == "shital@gmail.com" && password.toString() == "123456") {
                    var intent: Intent = Intent(context, Seller::class.java)
                    context.startActivity(intent)
                }
                else if(email.toString() == "temp@gmail.com" && password.toString() == "123456") {
                    var intent: Intent = Intent(context, BuyerActivity::class.java)
                    context.startActivity(intent);
                }

                Log.d("LoginScreen", "Attempting Login with Email: $email, Password: $password")
                // You would typically call a ViewModel function here to authenticate
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            Text(text = "Login")
        }

        // SignUp Text (Clickable)
        Text(
            text = "Don't have an Account? Sign Up",
            modifier = Modifier
                .padding(top = 16.dp)
                .clickable(onClick = {
                    // Make sure a class named 'SignUp' exists in your package
                    val intent = Intent(context, SignUp::class.java)
                    context.startActivity(intent)
                })
        )
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    ShitalHandloomTheme {
        LoginScreen()
    }
}