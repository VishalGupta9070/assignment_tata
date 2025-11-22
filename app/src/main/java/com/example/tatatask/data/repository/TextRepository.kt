package com.example.tatatask.data.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.BaseColumns
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.tatatask.data.model.RandomTextItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject
import dagger.hilt.android.qualifiers.ApplicationContext

class TextRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val CONTENT_URI: Uri =
        Uri.parse("content://com.iav.contestdataprovider/text")

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun generateRandom(maxLength: Int): RandomTextItem? =
        withContext(Dispatchers.IO) {

            Log.d("TextRepository", "Querying provider with maxLength = $maxLength")

            try {
                val projection = arrayOf(BaseColumns._ID, "data")

                val queryArgs = Bundle().apply {
                    putInt(ContentResolver.QUERY_ARG_LIMIT, maxLength)
                }

                val cursor = context.contentResolver.query(
                    CONTENT_URI,
                    projection,
                    queryArgs,
                    null
                )

                cursor?.use { c ->
                    if (c.moveToFirst()) {

                        val idIndex = c.getColumnIndex(BaseColumns._ID)
                        val dataIndex = c.getColumnIndex("data")

                        val providerId =
                            if (idIndex >= 0) c.getLong(idIndex) else -1L

                        val rawJson =
                            if (dataIndex >= 0) c.getString(dataIndex) else null

                        Log.d("TextRepository", "Provider ID = $providerId")
                        Log.d("TextRepository", "Raw JSON = $rawJson")

                        if (!rawJson.isNullOrEmpty()) {
                            val base = JSONObject(rawJson)
                            val json = base.optJSONObject("randomText") ?: base

                            val item = RandomTextItem(
                                localId = System.currentTimeMillis(),
                                value = json.optString("value", ""),
                                length = json.optInt("length", 0),
                                created = json.optString("created", ""),
                                providerId = providerId
                            )

                            Log.d("TextRepository", "Parsed item = $item")

                            return@withContext item
                        } else {
                            Log.w("TextRepository", "rawJson is null or empty")
                            return@withContext null
                        }
                    } else {
                        Log.w("TextRepository", "Cursor empty from provider")
                    }
                }

                Log.e("TextRepository", "Cursor was null or failed to moveToFirst")

                return@withContext null

            } catch (e: SecurityException) {
                Log.e("TextRepository", "Permission error: ${e.message}")
                return@withContext null
            } catch (e: Exception) {
                Log.e("TextRepository", "Error reading provider: ${e.message}")
                return@withContext null
            }
        }
}