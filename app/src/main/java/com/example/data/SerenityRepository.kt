package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLang
import com.example.model.ArtworkItem
import com.example.model.BilingualText
import com.example.model.SavedArtworkItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Context.serenityDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "serenity_glow_prefs"
)

data class PersistedSerenityData(
    val lang: AppLang,
    val favQuoteIds: Set<String>,
    val savedArtworks: List<SavedArtworkItem>,
    val customArtworks: List<ArtworkItem>
)

class SerenityRepository(private val context: Context) {

    private val keyLang = stringPreferencesKey("app_lang")
    private val keyFavQuotes = stringSetPreferencesKey("fav_quotes")
    private val keySavedArtworks = stringPreferencesKey("saved_artworks_json")
    private val keyCustomArtworks = stringPreferencesKey("custom_artworks_json")

    private val storageDir: File
        get() = File(context.filesDir, "serenity_artworks").apply { if (!exists()) mkdirs() }

    suspend fun loadPersistedData(): PersistedSerenityData = withContext(Dispatchers.IO) {
        val prefs = context.serenityDataStore.data.first()
        val lang = AppLang.fromCode(prefs[keyLang])
        val favs = prefs[keyFavQuotes] ?: emptySet()
        val saved = parseSavedArtworks(prefs[keySavedArtworks])
            .filter { File(it.previewPath).exists() && File(it.paintLayerPath).exists() }
        val custom = parseCustomArtworks(prefs[keyCustomArtworks])
            .filter { it.customFilePath != null && File(it.customFilePath).exists() }
        PersistedSerenityData(lang, favs, saved, custom)
    }

    suspend fun saveLanguage(lang: AppLang) {
        context.serenityDataStore.edit { it[keyLang] = lang.code }
    }

    suspend fun saveFavQuotes(ids: Set<String>) {
        context.serenityDataStore.edit { it[keyFavQuotes] = ids }
    }

    suspend fun saveArtworkToProfile(
        artworkId: String,
        title: String,
        compositeBitmap: Bitmap,
        paintBitmap: Bitmap,
        currentList: List<SavedArtworkItem>
    ): List<SavedArtworkItem> = withContext(Dispatchers.IO) {
        val id = System.currentTimeMillis().toString(36)
        val previewFile = File(storageDir, "preview_$id.png")
        val paintFile = File(storageDir, "paint_$id.png")

        FileOutputStream(previewFile).use { out ->
            compositeBitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        FileOutputStream(paintFile).use { out ->
            paintBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val entry = SavedArtworkItem(
            id = id,
            artworkId = artworkId,
            title = title,
            previewPath = previewFile.absolutePath,
            paintLayerPath = paintFile.absolutePath,
            savedAtMillis = System.currentTimeMillis()
        )

        val updated = (listOf(entry) + currentList).take(16)
        if (currentList.size >= 16) {
            currentList.drop(15).forEach { old ->
                File(old.previewPath).delete()
                File(old.paintLayerPath).delete()
            }
        }
        persistSavedArtworks(updated)
        updated
    }

    suspend fun deleteSavedArtwork(
        itemId: String,
        currentList: List<SavedArtworkItem>
    ): List<SavedArtworkItem> = withContext(Dispatchers.IO) {
        currentList.find { it.id == itemId }?.let { target ->
            File(target.previewPath).delete()
            File(target.paintLayerPath).delete()
        }
        val updated = currentList.filterNot { it.id == itemId }
        persistSavedArtworks(updated)
        updated
    }

    suspend fun saveCustomArtworkBitmap(
        name: String,
        lineArtBitmap: Bitmap,
        currentCustom: List<ArtworkItem>
    ): Pair<ArtworkItem, List<ArtworkItem>> = withContext(Dispatchers.IO) {
        val id = "custom_${System.currentTimeMillis().toString(36)}"
        val file = File(storageDir, "$id.png")
        FileOutputStream(file).use { out ->
            lineArtBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val item = ArtworkItem(
            id = id,
            title = BilingualText(name, name),
            customFilePath = file.absolutePath
        )
        val updated = listOf(item) + currentCustom
        persistCustomArtworks(updated)
        item to updated
    }

    suspend fun loadBitmapFromFile(path: String): Bitmap? = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists()) return@withContext null
        BitmapFactory.decodeFile(file.absolutePath)
    }

    suspend fun exportPngToGallery(bitmap: Bitmap, baseFileName: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val fileName = "${baseFileName}_${System.currentTimeMillis()}.png"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/SerenityGlow"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: return@withContext false
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    true
                } else {
                    val exportDir = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                        "SerenityGlow"
                    ).apply { if (!exists()) mkdirs() }
                    val outFile = File(exportDir, fileName)
                    FileOutputStream(outFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    true
                }
            } catch (_: Exception) {
                false
            }
        }

    private suspend fun persistSavedArtworks(list: List<SavedArtworkItem>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("artworkId", item.artworkId)
                    put("title", item.title)
                    put("previewPath", item.previewPath)
                    put("paintLayerPath", item.paintLayerPath)
                    put("savedAtMillis", item.savedAtMillis)
                }
            )
        }
        context.serenityDataStore.edit { it[keySavedArtworks] = arr.toString() }
    }

    private suspend fun persistCustomArtworks(list: List<ArtworkItem>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("titleAr", item.title.ar)
                    put("titleEn", item.title.en)
                    put("customFilePath", item.customFilePath ?: "")
                }
            )
        }
        context.serenityDataStore.edit { it[keyCustomArtworks] = arr.toString() }
    }

    private fun parseSavedArtworks(raw: String?): List<SavedArtworkItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        SavedArtworkItem(
                            id = o.getString("id"),
                            artworkId = o.getString("artworkId"),
                            title = o.getString("title"),
                            previewPath = o.getString("previewPath"),
                            paintLayerPath = o.getString("paintLayerPath"),
                            savedAtMillis = o.optLong("savedAtMillis", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseCustomArtworks(raw: String?): List<ArtworkItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val path = o.optString("customFilePath", "").ifBlank { null }
                    add(
                        ArtworkItem(
                            id = o.getString("id"),
                            title = BilingualText(
                                ar = o.getString("titleAr"),
                                en = o.getString("titleEn")
                            ),
                            customFilePath = path
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
