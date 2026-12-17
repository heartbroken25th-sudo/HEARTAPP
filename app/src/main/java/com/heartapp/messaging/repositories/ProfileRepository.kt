// ... (existing code)
suspend fun uploadAvatar(
    userId: String,
    bytes: ByteArray,
    extension: String
): ProfileUpdateResult {
    return try {
        val bucket = storage.from(SupabaseClientProvider.AVATAR_BUCKET)
        val path = "$userId/avatar.$extension"
        val contentType = when (extension.lowercase()) {
            "png" -> io.ktor.http.ContentType.Image.PNG
            "webp" -> io.ktor.http.ContentType.Image("webp")
            else -> io.ktor.http.ContentType.Image.JPEG
        }

        bucket.upload(path = path, data = bytes) {
            upsert = true
            this.contentType = contentType
        }
        // ... (rest of the existing code)
    } catch (e: Exception) {
        // ...
    }
}
