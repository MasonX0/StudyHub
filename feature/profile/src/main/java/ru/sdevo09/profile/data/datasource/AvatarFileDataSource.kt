package ru.sdevo09.profile.data.datasource

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.ContentResolver
import okhttp3.MediaType.Companion.toMediaTypeOrNull

internal class AvatarFileDataSource(private val resolver: ContentResolver) {
    suspend fun read(uri: String): okhttp3.MultipartBody.Part = withContext(Dispatchers.IO) {
        val image = android.net.Uri.parse(uri)
        val mime = requireNotNull(resolver.getType(image)).also { require(it.startsWith("image/")) }
        val extension = requireNotNull(android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(mime))
        val body = object : okhttp3.RequestBody() {
            override fun contentType() = mime.toMediaTypeOrNull()
            override fun writeTo(sink: okio.BufferedSink) {
                requireNotNull(resolver.openInputStream(image)).use { input ->
                    input.copyTo(sink.outputStream())
                }
            }
        }
        okhttp3.MultipartBody.Part.createFormData("file", "avatar.$extension", body)
    }
}
