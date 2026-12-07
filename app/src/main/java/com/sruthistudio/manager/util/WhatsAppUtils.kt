package com.sruthistudio.manager.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

object WhatsAppUtils {
    fun shareOnWhatsApp(context: Context, phone: String, message: String) {
        try {
            val cleanedPhone = phone.replace("+", "").replace(" ", "")
            val url = "https://api.whatsapp.com/send?phone=$cleanedPhone&text=${URLEncoder.encode(message, "UTF-8")}"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "WhatsApp not installed or invalid number", Toast.LENGTH_SHORT).show()
        }
    }
}
