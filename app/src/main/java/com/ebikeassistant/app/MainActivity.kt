package com.ebikeassistant.app

import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {
    private val green = 0xFF168653.toInt()
    private val dark = 0xFF18332A.toInt()
    private val muted = 0xFF718078.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFFF5F7F6.toInt())
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20))
            setBackgroundColor(green)
        }
        header.addView(label("E-BIKE ASSISTANT", 13f, 0xFFD9F3E5.toInt(), true))
        header.addView(label("Asisten teknisi kendaraan listrik", 21f, 0xFFFFFFFF.toInt(), true).apply {
            setPadding(0, dp(8), 0, dp(4))
        })
        header.addView(label("Panduan service • Diagnosis • Kalkulator", 13f, 0xFFE7F6ED.toInt()))
        page.addView(header)

        val scroll = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16))
        }
        content.addView(label("Selamat datang", 20f, dark, true))
        content.addView(label("Pilih alat bantu untuk memeriksa sepeda listrik atau motor listrik.", 14f, muted).apply {
            setPadding(0, dp(5), 0, dp(16))
        })
        content.addView(label("ALAT BANTU UTAMA", 12f, green, true).apply {
            setPadding(dp(2), dp(4), dp(2), dp(10))
        })

        val modules = listOf(
            Triple("Diagnosis Kerusakan", "Telusuri gejala dan kemungkinan penyebab masalah.", "01"),
            Triple("Panduan Service", "Ikuti langkah pemeriksaan dan perbaikan bertahap.", "02"),
            Triple("Pemeriksaan Baterai", "Pelajari tegangan, kapasitas, sel, dan BMS.", "03"),
            Triple("Controller & Kelistrikan", "Periksa throttle, sensor Hall, rem, dan kabel.", "04"),
            Triple("Motor BLDC", "Panduan pemeriksaan motor dan konektornya.", "05"),
            Triple("Diagram Kabel", "Referensi jalur kabel dan fungsi konektor.", "06"),
            Triple("Kalkulator Teknisi", "Hitung volt, ampere, watt, ohm, dan kapasitas.", "07"),
            Triple("Kode Error", "Cari arti kode gangguan kendaraan listrik.", "08"),
            Triple("Riwayat Service", "Simpan catatan pekerjaan dan hasil pemeriksaan.", "09")
        )
        modules.forEach { (title, description, number) ->
            content.addView(moduleCard(number, title, description))
        }
        content.addView(label("Keselamatan: gunakan alat ukur sesuai rating. Hindari hubungan singkat baterai dan jangan melewati proteksi BMS.", 12f, muted).apply {
            setPadding(4, dp(14), 4, dp(20))
        })
        scroll.addView(content)
        page.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(page)
    }

    private fun moduleCard(number: String, title: String, description: String): MaterialCardView {
        val card = MaterialCardView(this).apply {
            radius = dp(14).toFloat()
            cardElevation = dp(1).toFloat()
            setCardBackgroundColor(0xFFFFFFFF.toInt())
            strokeWidth = dp(1)
            strokeColor = 0xFFE7ECE9.toInt()
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(10)
            }
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14))
        }
        val badge = TextView(this).apply {
            text = number
            textSize = 13f
            setTextColor(green)
            gravity = Gravity.CENTER
            setBackgroundColor(0xFFE7F5ED.toInt())
            setPadding(dp(10), dp(10), dp(10), dp(10))
        }
        row.addView(badge, LinearLayout.LayoutParams(dp(42), dp(42)))
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        texts.addView(label(title, 15f, dark, true))
        texts.addView(label(description, 12f, muted).apply { setPadding(0, dp(4), 0, 0) })
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(label("›", 25f, green, true))
        card.addView(row)
        return card
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
