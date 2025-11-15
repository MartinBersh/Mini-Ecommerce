package com.example.ecommerce

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit) {
    val userEmail = remember { mutableStateOf("") }
    val userPassword = remember { mutableStateOf("") }
    val isPasswordVisible = remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val firestore = Firebase.firestore

    Scaffold(modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text(
                text = "Bienvenido",
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                fontSize = 30.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            OutlinedTextField(
                value = userEmail.value,
                onValueChange = { userEmail.value = it },
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(0.8f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = userPassword.value,
                onValueChange = { userPassword.value = it },
                label = { Text("Contraseña") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (isPasswordVisible.value)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(0.8f),
                trailingIcon = {
                    TextButton(onClick = {
                        isPasswordVisible.value = !isPasswordVisible.value
                    }) {
                        Text(
                            if (isPasswordVisible.value) "Ocultar" else "Ver",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(55.dp),
                onClick = {
                    val email = userEmail.value
                    val pass = userPassword.value

                    if (email.isBlank() || pass.isBlank()) {
                        Toast.makeText(
                            ctx,
                            "Por favor ingrese sus credenciales",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        firestore.collection("usuarios")
                            .document(email)
                            .get()
                            .addOnSuccessListener { doc ->
                                if (doc.exists()) {
                                    val storedPassword = doc.getString("password")
                                    if (storedPassword == pass) {
                                        Toast.makeText(ctx, "Inicio exitoso", Toast.LENGTH_SHORT)
                                            .show()
                                        onLoginSuccess(email)
                                    } else {
                                        Toast.makeText(ctx, "Contraseña incorrecta", Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                } else {
                                    Toast.makeText(ctx, "Usuario no encontrado", Toast.LENGTH_SHORT)
                                        .show()
                                }
                            }
                    }
                }
            ) {
                Text(text = "Iniciar Sesión")
            }
        }
    }
}