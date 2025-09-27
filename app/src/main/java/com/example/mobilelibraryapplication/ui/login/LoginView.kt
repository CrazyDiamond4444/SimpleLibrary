package com.example.mobilelibraryapplication.ui.login

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mobilelibraryapplication.viewModel.AuthViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun LoginView(navController: NavController, viewModel: AuthViewModel) {

    var eMail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current

    val auth = Firebase.auth

    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Login to save your data and access it through different devices.")

                OutlinedTextField(
                    value = eMail,
                    onValueChange = { eMail = it },
                    label = { Text("E-Mail") })
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") })
                Row(horizontalArrangement = Arrangement.SpaceAround) {

                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Cancel")
                    }

                    TextButton(onClick = {
                        if (eMail.isNotEmpty() && password.isNotEmpty()) {
                            auth.createUserWithEmailAndPassword(eMail.trim(), password.trim())
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        Toast.makeText(
                                            context, "User created successfully", Toast.LENGTH_SHORT
                                        ).show()
                                        viewModel.refreshCurrentUser()
                                        navController.popBackStack()
                                    } else {
                                        val msg = task.exception?.localizedMessage
                                            ?: "User creation failed"
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                }
                        } else Toast.makeText(
                            context,
                            "Please fill in all fields",
                            Toast.LENGTH_SHORT
                        ).show()
                    }) {
                        Text("Create Account")
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Have an account?")
                    TextButton(modifier = Modifier.padding(top = 16.dp), onClick = {
                        if (eMail.isNotEmpty() && password.isNotEmpty()) {
                            auth.signInWithEmailAndPassword(eMail.trim(), password.trim())
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        Toast.makeText(
                                            context, "User created successfully", Toast.LENGTH_SHORT
                                        ).show()
                                        viewModel.refreshCurrentUser()
                                        navController.popBackStack()
                                    } else {
                                        val msg = task.exception?.localizedMessage
                                            ?: "User creation failed"
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                }
                        } else Toast.makeText(
                            context,
                            "Please fill in all fields",
                            Toast.LENGTH_SHORT
                        ).show()
                    }) {
                        Text(text = "Log in")
                    }
                }


            }
        }
    }
}