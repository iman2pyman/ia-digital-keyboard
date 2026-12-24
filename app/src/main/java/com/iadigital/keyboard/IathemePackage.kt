package com.iadigital.keyboard

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Safe, declarative .iatheme package reader/writer.
 *
 * A package is a ZIP containing manifest.json and, optionally,
 * assets/background.png. Imported packages never contain executable code.
 */
data class IathemeDocument(
    val id: String,
    val name: String,
    val background: String,
    val surface: String,
    val key: String,
    val accent: String,
    val text: String,
    val specialKey: String,
    val keyShape: String,
    val glow: Boolean,
    val backgroundImage: ByteArray? = null
)

object IathemePackage {
    private const val MAX_ARCHIVE_BYTES = 8 * 1024 * 1024
    private const val MAX_IMAGE_BYTES = 5 * 1024 * 1024
    private const val MAX_ENTRIES = 4
    private const val MAX_IMAGE_DIMENSION = 4096
    private const val MANIFEST = "manifest.json"
    private const val BACKGROUND = "assets/background.png"

    fun import(context: Context, uri: Uri): IathemeDocument {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open theme file")
        return input.use { read(it) }
    }

    fun read(input: InputStream): IathemeDocument {
        var totalBytes = 0
        var entryCount = 0
        var manifest: ByteArray? = null
        var image: ByteArray? = null
        val zip = ZipInputStream(input)
        zip.use { stream ->
            while (true) {
                val entry = stream.nextEntry ?: break
                entryCount++
                require(entryCount <= MAX_ENTRIES) { "Too many files in theme package" }
                require(!entry.isDirectory) { "Folders are not allowed in theme package" }
                val name = entry.name
                require(!name.startsWith("/") && !name.contains("..") &&
                    !name.contains('\\') && name in setOf(MANIFEST, BACKGROUND)) {
                    "Unsupported or unsafe file path"
                }
                val limit = if (name == MANIFEST) 64 * 1024 else MAX_IMAGE_BYTES
                val bytes = readLimited(stream, limit).also { totalBytes += it.size }
                require(totalBytes <= MAX_ARCHIVE_BYTES) { "Theme package is too large" }
                when (name) {
                    MANIFEST -> {
                        require(manifest == null) { "Duplicate manifest" }
                        manifest = bytes
                    }
                    BACKGROUND -> {
                        require(image == null) { "Duplicate background image" }
                        image = bytes
                    }
                }
                stream.closeEntry()
            }
        }
        val jsonBytes = manifest ?: throw IllegalArgumentException("manifest.json is missing")
        val json = JSONObject(String(jsonBytes, Charsets.UTF_8))
        require(json.optInt("formatVersion", -1) == 1) { "Unsupported theme format version" }
        val id = json.getString("id").trim()
        val name = json.getString("name").trim()
        require(id.matches(Regex("[a-zA-Z0-9_-]{1,48}"))) { "Invalid theme id" }
        require(name.isNotBlank() && name.length <= 48) { "Invalid theme name" }

        image?.let { bytes ->
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            require(options.outWidth in 1..MAX_IMAGE_DIMENSION &&
                options.outHeight in 1..MAX_IMAGE_DIMENSION) { "Invalid background image dimensions" }
            require(options.outMimeType == "image/png") { "Background must be a PNG image" }
        }

        return IathemeDocument(
            id = id,
            name = name,
            background = color(json, "background", "#090812"),
            surface = color(json, "surface", "#141022"),
            key = color(json, "key", "#221D30"),
            accent = color(json, "accent", "#B99AFF"),
            text = color(json, "text", "#FFFFFF"),
            specialKey = color(json, "specialKey", "#B99AFF"),
            keyShape = json.optString("keyShape", "rounded").also {
                require(it in setOf("rounded", "pill", "square")) { "Unsupported key shape" }
            },
            glow = json.optBoolean("glow", false),
            backgroundImage = image
        )
    }

    fun export(document: IathemeDocument, output: java.io.OutputStream) {
        val json = JSONObject().apply {
            put("format", "iatheme")
            put("formatVersion", 1)
            put("id", document.id)
            put("name", document.name)
            put("background", normalizeColor(document.background))
            put("surface", normalizeColor(document.surface))
            put("key", normalizeColor(document.key))
            put("accent", normalizeColor(document.accent))
            put("text", normalizeColor(document.text))
            put("specialKey", normalizeColor(document.specialKey))
            put("keyShape", document.keyShape)
            put("glow", document.glow)
            if (document.backgroundImage != null) put("backgroundImage", BACKGROUND)
        }
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(MANIFEST))
            zip.write(json.toString(2).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            document.backgroundImage?.let {
                require(it.size <= MAX_IMAGE_BYTES) { "Background image is too large" }
                zip.putNextEntry(ZipEntry(BACKGROUND))
                zip.write(it)
                zip.closeEntry()
            }
        }
    }

    private fun color(json: JSONObject, key: String, fallback: String): String =
        normalizeColor(json.optString(key, fallback))

    private fun normalizeColor(value: String): String {
        require(Regex("#[0-9a-fA-F]{6}").matches(value)) { "Invalid color value" }
        return value.uppercase()
    }

    private fun readLimited(input: InputStream, limit: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var count: Int
        while (input.read(buffer).also { count = it } != -1) {
            require(output.size() + count <= limit) { "Theme entry is too large" }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }
}
