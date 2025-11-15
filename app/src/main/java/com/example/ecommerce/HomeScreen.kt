package com.example.ecommerce

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

data class Product(
    val image: String = "",
    val name: String = "",
    val description: String = "",
    val price: Long = 0
)

@Composable
fun HomeScreen(username: String, onLogout: () -> Unit) {
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    val firestore = Firebase.firestore

    // Obtener productos de Firebase
    LaunchedEffect(Unit) {
        firestore.collection("productos").get().addOnSuccessListener { querySnapshot ->
            val productList = querySnapshot.documents.mapNotNull { document ->
                document.toObject(Product::class.java)
            }
            products = productList
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Hola, $username",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.headlineMedium
            )

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("Cerrar sesión")
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(products) { prod ->
                    ProductCard(product = prod)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(0.6f)
                ) {
                    Text("Cerrar sesión")
                }
            }
        }
    }
}