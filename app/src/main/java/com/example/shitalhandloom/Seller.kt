package com.example.shitalhandloom

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts // For GetContent()
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import android.content.Context
import android.util.Log.e
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.shitalhandloom.ui.theme.ShitalHandloomTheme
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import java.util.UUID
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import com.google.firebase.auth.auth
import android.util.Log

class Seller : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val auth = Firebase.auth
        auth.signInAnonymously()
            .addOnSuccessListener {
                Log.d("Firebase", "Successfully signed in anonymously! UID: ${it.user?.uid}")
            }
            .addOnFailureListener {
                Log.e("Firebase", "Anonymous sign-in failed. Check if you enabled it in Console!", it)
            }
        enableEdgeToEdge()
        setContent {
            ShitalHandloomTheme {
                UploadScreen()
            }
        }
    }
}

// 1. UPDATED: Save to Firestore
fun saveProductToFireStore(
    context: Context,
    title: String,
    description: String,
    price: String,
    keywords: String,
    imageUrl: String
) {
    val productData = hashMapOf(
        "title" to title,
        "description" to description,
        "price" to price,
        "keywords" to keywords.lowercase(), // Save lowercase for easier searching later
        "imageUrl" to imageUrl,
        "timestamp" to FieldValue.serverTimestamp()
    )

    Firebase.firestore.collection("products")
        .add(productData)
        .addOnSuccessListener {
            Toast.makeText(context, "Success: Product & Image Saved!", Toast.LENGTH_LONG).show()
        }
        .addOnFailureListener { e ->
            Toast.makeText(context, "Firestore Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
}

// 2. FIXED: Upload Data (Uses ImgBB for Image, Firestore for Info)
fun uploadData(context: Context, title: String, description: String, price: String, keyword: String, image: Uri?) {
    if (image == null) {
        Toast.makeText(context, "Please select an image first", Toast.LENGTH_SHORT).show()
        return
    }

    // GET YOUR API KEY FROM: https://api.imgbb.com/
    val apiKey = "9053d92e31717dd7d5988b7b9f3b71f9"
    val client = OkHttpClient()

    // Read Image Bytes
    val inputStream = context.contentResolver.openInputStream(image)
    val bytes = inputStream?.readBytes() ?: return
    inputStream.close()

    val requestBody = MultipartBody.Builder()
        .setType(MultipartBody.FORM)
        .addFormDataPart("image", "${UUID.randomUUID()}.jpg", bytes.toRequestBody("image/*".toMediaTypeOrNull()))
        .build()

    val request = Request.Builder()
        .url("https://api.imgbb.com/1/upload?key=$apiKey")
        .post(requestBody)
        .build()

    // Show a "Loading" toast
    Toast.makeText(context, "Uploading Image...", Toast.LENGTH_SHORT).show()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            // Use runOnUiThread because networking happens on a background thread
            (context as? Seller)?.runOnUiThread {
                Toast.makeText(context, "Image Upload Failed", Toast.LENGTH_SHORT).show()
            }
        }

        override fun onResponse(call: Call, response: Response) {
            val responseData = response.body?.string()
            if (response.isSuccessful && responseData != null) {
                val json = JSONObject(responseData)
                val uploadedUrl = json.getJSONObject("data").getString("url")

                // Now save all text info + the new URL to Firestore
                (context as? Seller)?.runOnUiThread {
                    saveProductToFireStore(context, title, description, price, keyword, uploadedUrl)
                }
            }
        }
    })
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UploadScreen() {
    var title  by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var keywords by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val context = LocalContext.current
    //remember launcher will remember the result getted by another app and activity result contract set a contract to get media form another app
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {uri : Uri? ->
        if(uri !=null) {
            selectedImageUri = uri
        }
        else {
            Toast.makeText(context, "Error in picking Image", Toast.LENGTH_SHORT).show()
        }
    }

    Column (
        modifier = Modifier.fillMaxSize()
            .padding(16.dp),
        horizontalAlignment =  Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Upload New Product", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Button(onClick = {imagePicker.launch("image/*")}){
            Text("Select Product")
        }
        Spacer(Modifier.height(16.dp))

        selectedImageUri?.let { uri ->
            AsyncImage(
                model = uri,
                "Selected Product Image Preview",
                modifier = Modifier.size(100.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = title, onValueChange = {title = it}, label = {Text("Product Title")}, modifier = Modifier.fillMaxWidth().padding(0.dp))

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = description , onValueChange = {description = it}, label = {Text("Description Of Product")}, modifier = Modifier.fillMaxWidth().height(100.dp))

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = price, onValueChange = {price = it}, label = {Text("Price of Product")}, modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = keywords, onValueChange = {keywords = it}, label = {Text("Keyword to Search")}, modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                uploadData(
                    context = context,
                    title = title,
                    description = description,
                    price = price,
                    keyword = keywords,
                    image = selectedImageUri
                )
            },
            modifier = Modifier.fillMaxWidth()

        ) {
            Text("Submit")
        }

    }



}