package com.smart.keyboard

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { saveImageSticker(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("kb_prefs", Context.MODE_PRIVATE)

        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        val title = TextView(this).apply {
            text = "Smart Keyboard Settings"
            textSize = 24f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        layout.addView(title)

        // ১. কিবোর্ড চালু ও সিলেক্ট করার বাটন
        val btnEnable = Button(this).apply {
            text = "1. Enable Keyboard in Settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }
        val btnSelect = Button(this).apply {
            text = "2. Select Smart Keyboard"
            setOnClickListener {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }
        val btnMic = Button(this).apply {
            text = "3. Allow Microphone (For Voice Input)"
            setOnClickListener {
                if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this@MainActivity, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
                } else {
                    Toast.makeText(this@MainActivity, "Microphone already enabled!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(btnEnable)
        layout.addView(btnSelect)
        layout.addView(btnMic)

        // ২. গ্যালারি থেকে ইমেজ / PNG স্টিকার অ্যাড করার সেকশন
        val imgStickerLabel = TextView(this).apply {
            text = "\nImage / PNG Stickers (WhatsApp ও Messenger-এর জন্য):"
            textSize = 18f
            setPadding(0, 24, 0, 8)
        }
        val btnPickImg = Button(this).apply {
            text = "🖼️ Pick Image / PNG Sticker from Gallery"
            setOnClickListener { pickImageLauncher.launch("image/*") }
        }
        val btnClearImgStickers = Button(this).apply {
            text = "Clear Image Stickers"
            setOnClickListener {
                val dir = File(filesDir, "stickers")
                if (dir.exists()) dir.deleteRecursively()
                Toast.makeText(this@MainActivity, "All Image Stickers Cleared!", Toast.LENGTH_SHORT).show()
            }
        }
        layout.addView(imgStickerLabel)
        layout.addView(btnPickImg)
        layout.addView(btnClearImgStickers)

        // ৩. সিগনেচার সেটিংস
        val sigLabel = TextView(this).apply {
            text = "\nYour Signature (কিবোর্ডের ✍️ বাটনে চাপলেই বসবে):"
            textSize = 18f
            setPadding(0, 24, 0, 8)
        }
        val sigInput = EditText(this).apply {
            hint = "e.g. — Tahmid Islam"
            setText(prefs.getString("user_signature", "\n— Sent via Smart Keyboard"))
        }
        val btnSaveSig = Button(this).apply {
            text = "Save Signature"
            setOnClickListener {
                prefs.edit().putString("user_signature", sigInput.text.toString()).apply()
                Toast.makeText(this@MainActivity, "Signature Saved!", Toast.LENGTH_SHORT).show()
            }
        }
        layout.addView(sigLabel)
        layout.addView(sigInput)
        layout.addView(btnSaveSig)

        // ৪. টেক্সট কাস্টম স্টিকার অ্যাড করার অপশন
        val stickerLabel = TextView(this).apply {
            text = "\nAdd Text Custom Sticker:"
            textSize = 18f
            setPadding(0, 24, 0, 8)
        }
        val stickerInput = EditText(this).apply {
            hint = "e.g. ★ ধন্যবাদ ★, Good Night ✨"
        }
        val btnAddSticker = Button(this).apply {
            text = "Add to Custom Stickers"
            setOnClickListener {
                val newSticker = stickerInput.text.toString().trim()
                if (newSticker.isNotEmpty()) {
                    val existing = prefs.getString("custom_stickers", "") ?: ""
                    val updated = if (existing.isEmpty()) newSticker else "$existing|||$newSticker"
                    prefs.edit().putString("custom_stickers", updated).apply()
                    stickerInput.text.clear()
                    Toast.makeText(this@MainActivity, "Custom Sticker Added!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(stickerLabel)
        layout.addView(stickerInput)
        layout.addView(btnAddSticker)

        // ৫. থিম সিলেক্টর
        val themeLabel = TextView(this).apply {
            text = "\nSelect Theme:"
            textSize = 18f
            setPadding(0, 24, 0, 12)
        }
        layout.addView(themeLabel)

        val themeButtons = listOf(
            "Dark Mode" to Triple("#1E1E1E", "#333333", "#FFFFFF"),
            "White Mode" to Triple("#EAEAEA", "#FFFFFF", "#111111"),
            "Ocean Blue" to Triple("#0D1B2A", "#1B263B", "#E0E1DD"),
            "Emerald Forest" to Triple("#064E3B", "#047857", "#ECFDF5"),
            "Sunset Purple" to Triple("#2E1065", "#4C1D95", "#F5F3FF")
        )

        themeButtons.forEach { (name, colors) ->
            val btn = Button(this).apply {
                text = name
                setBackgroundColor(Color.parseColor(colors.second))
                setTextColor(Color.parseColor(colors.third))
                setOnClickListener {
                    prefs.edit()
                        .putString("bg_color", colors.first)
                        .putString("key_color", colors.second)
                        .putString("text_color", colors.third)
                        .apply()
                    Toast.makeText(this@MainActivity, "$name Applied!", Toast.LENGTH_SHORT).show()
                }
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.setMargins(0, 8, 0, 8)
            layout.addView(btn, lp)
        }

        // ৬. কাস্টম থিম অ্যাড করার অপশন
        val customLabel = TextView(this).apply {
            text = "\nAdd Custom Theme (Hex Code):"
            textSize = 18f
            setPadding(0, 24, 0, 12)
        }
        val bgInput = EditText(this).apply { hint = "Background Color (e.g. #000000)" }
        val keyInput = EditText(this).apply { hint = "Key Color (e.g. #222222)" }
        val txtInput = EditText(this).apply { hint = "Text Color (e.g. #00FFCC)" }
        val btnSaveCustom = Button(this).apply {
            text = "Save Custom Theme"
            setOnClickListener {
                try {
                    val bg = bgInput.text.toString().trim()
                    val key = keyInput.text.toString().trim()
                    val txt = txtInput.text.toString().trim()
                    Color.parseColor(bg); Color.parseColor(key); Color.parseColor(txt)
                    prefs.edit()
                        .putString("bg_color", bg)
                        .putString("key_color", key)
                        .putString("text_color", txt)
                        .apply()
                    Toast.makeText(this@MainActivity, "Custom Theme Saved!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Invalid Hex Code! Use format like #121212", Toast.LENGTH_SHORT).show()
                }
            }
        }
        layout.addView(customLabel)
        layout.addView(bgInput)
        layout.addView(keyInput)
        layout.addView(txtInput)
        layout.addView(btnSaveCustom)

        // ৭. টেস্ট করার বক্স
        val testBox = EditText(this).apply {
            hint = "\nTap here to test your keyboard..."
            gravity = Gravity.TOP
            minLines = 3
        }
        layout.addView(testBox)

        scroll.addView(layout)
        setContentView(scroll)
    }

    private fun saveImageSticker(uri: Uri) {
        try {
            val stickerDir = File(filesDir, "stickers")
            if (!stickerDir.exists()) stickerDir.mkdirs()

            val mimeType = contentResolver.getType(uri) ?: "image/png"
            val ext = when {
                mimeType.contains("jpeg") || mimeType.contains("jpg") -> "jpg"
                mimeType.contains("webp") -> "webp"
                mimeType.contains("gif") -> "gif"
                else -> "png"
            }

            val destFile = File(stickerDir, "sticker_${System.currentTimeMillis()}.$ext")
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            Toast.makeText(this, "Image Sticker Saved! Open 🏷️ in keyboard.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to save image: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
