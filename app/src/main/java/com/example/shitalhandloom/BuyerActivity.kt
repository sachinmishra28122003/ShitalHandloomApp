package com.example.shitalhandloom

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity // Fix: Correct import for ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage // For images
import com.example.shitalhandloom.ui.theme.ShitalHandloomTheme
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObjects
import com.example.shitalhandloom.Product
// Data class must be outside or in a separate file

class BuyerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShitalHandloomTheme {
                MainBuyerScreen()
            }
        }
    }
}

@Composable
fun MainBuyerScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") } // Added search state

    Scaffold(
        topBar = {
            TopSearchBar(
                userName = "User",
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )
        },
        bottomBar = { BottomNavigationBar(selectedTab) { selectedTab = it } }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (selectedTab) {
                0 -> HomeScreen(searchQuery)
                1 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Orders Screen") }
                2 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Account Screen") }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar {
        val items = listOf("Home", "Orders", "Account")
        val icons = listOf(Icons.Default.Home, Icons.Default.List, Icons.Default.Person)

        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                label = { Text(item) },
                icon = { Icon(icons[index], contentDescription = item) }
            )
        }
    }
}

@Composable
fun HomeScreen(searchQuery: String) {
    var products by remember { mutableStateOf(listOf<Product>()) }
    val db = Firebase.firestore

    LaunchedEffect(Unit) {
        db.collection("products")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Log.e("Firebase", "Actual Data Error: ${error.message}")
                    return@addSnapshotListener
                }
                if (value != null) {
                    val list = value.toObjects(Product::class.java)
                    Log.d("Firebase", "SUCCESS! Fetched ${list.size} products")
                    products = list
                }
            }
//            .addSnapshotListener { value, error ->
//                if (value != null) {
//                    products = value.toObjects(Product::class.java)
//                }
//            }
    }

    // Filter products based on search
    val filteredProducts = if (searchQuery.isEmpty()) {
        products
    } else {
        products.filter { it.title.contains(searchQuery, ignoreCase = true) || it.keywords.contains(searchQuery, ignoreCase = true) }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().padding(8.dp)
    ) {
        items(filteredProducts.size) { index ->
            ProductCard(filteredProducts[index])
        }
    }
}

@Composable
fun ProductCard(product: Product) {
    Card(
        modifier = Modifier.padding(8.dp).fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.title,
                modifier = Modifier.fillMaxWidth().height(150.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(product.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text("₹${product.price}", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopSearchBar(userName: String, query: String, onQueryChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "Logo",
                modifier = Modifier.size(30.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(8.dp))
            Text("Shital Handloom", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            Text("Hi, $userName", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search products...") },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )
    }
}