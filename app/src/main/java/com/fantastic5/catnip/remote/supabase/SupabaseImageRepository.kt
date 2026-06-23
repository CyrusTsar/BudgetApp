package com.fantastic5.catnip.remote.supabase

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import com.fantastic5.catnip.util.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

class SupabaseImageRepository(
    private val context: Context
) {
    private val client = OkHttpClient()

    private val supabaseUrl = SupabaseConfig.SUPABASE_URL
    private val supabaseAnonKey = SupabaseConfig.SUPABASE_ANON_KEY
    private val bucketName = SupabaseConfig.BUCKET_NAME

    suspend fun uploadExpenseImage(
        userId: String,
        imageUri: String
    ): String = withContext(Dispatchers.IO) {
        val uri = imageUri.toUri()

        val bytes = context.contentResolver
            .openInputStream(uri)
            ?.use { it.readBytes() }
            ?: throw Exception("Could not read image")

        val fileName = "$userId/${UUID.randomUUID()}.jpg"

        val requestBody = bytes.toRequestBody(
            "image/jpeg".toMediaType()
        )

        val request = Request.Builder()
            .url("$supabaseUrl/storage/v1/object/$bucketName/$fileName")
            .addHeader("apikey", supabaseAnonKey)
            .addHeader("Authorization", "Bearer $supabaseAnonKey")
            .addHeader("Content-Type", "image/jpeg")
            .post(requestBody)
            .build()

        val response = client.newCall(request).execute()

        if (!response.isSuccessful) {
            val body = response.body?.string()
            throw Exception("Image upload failed: ${response.code} ${response.message} $body")
        }

        "$supabaseUrl/storage/v1/object/public/$bucketName/$fileName"
    }

    suspend fun deleteExpenseImage(imageUrl: String) = withContext(Dispatchers.IO) {
        val marker = "/storage/v1/object/public/$bucketName/"

        if (!imageUrl.contains(marker)) {
            throw Exception("Invalid Supabase image URL: $imageUrl")
        }

        val filePath = imageUrl.substringAfter(marker)

        Log.d("SUPABASE_DELETE", "filePath=$filePath")

        val request = Request.Builder()
            .url("$supabaseUrl/storage/v1/object/$bucketName/$filePath")
            .addHeader("apikey", supabaseAnonKey)
            .addHeader("Authorization", "Bearer $supabaseAnonKey")
            .delete()
            .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string()

        Log.d("SUPABASE_DELETE", "response=${response.code} body=$body")

        if (!response.isSuccessful) {
            throw Exception(
                "Image delete failed: ${response.code} ${response.message} $body"
            )
        }
    }
}