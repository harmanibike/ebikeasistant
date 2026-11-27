package com.ebikeassistant.app

import android.os.Bundle
import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.pm.PackageManager
import android.os.Build
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.text.InputType
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import com.google.android.material.card.MaterialCardView
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private val green = 0xFF168653.toInt()
    private val dark = 0xFF18332A.toInt()
    private val muted = 0xFF718078.toInt()
    private val pageColor = 0xFFF5F7F6.toInt()
    private var isDashboardVisible = true
    private var sensorBleManager: SensorBleManager? = null
    private var sensorScanPending = false

    private val modules = listOf(
        Triple("Diagnosis Kerusakan", "Telusuri gejala dan kemungkinan penyebab masalah.", "01"),
        Triple("Panduan Service", "Ikuti langkah pemeriksaan dan perbaikan bertahap.", "02"),
        Triple("Pemeriksaan Baterai", "Pelajari tegangan, kapasitas, sel, dan BMS.", "03"),
        Triple("Controller & Kelistrikan", "Periksa throttle, sensor Hall, rem, dan kabel.", "04"),
        Triple("Motor BLDC", "Panduan pemeriksaan motor dan konektornya.", "05"),
        Triple("Diagram Kabel", "Referensi jalur kabel dan fungsi konektor.", "06"),
        Triple("Kalkulator Teknisi", "Hitung volt, ampere, watt, ohm, dan kapasitas.", "07"),
        Triple("Kode Error", "Cari arti kode gangguan kendaraan listrik.", "08"),
        Triple("Riwayat Service", "Simpan catatan pekerjaan dan hasil pemeriksaan.", "09"),
        Triple("Koneksi Sensor", "Persiapan koneksi sensor eksternal melalui BLE.", "10")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showDashboard()
    }

    private fun showDashboard() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(pageColor)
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
        modules.forEach { (title, description, number) ->
            content.addView(moduleCard(number, title, description))
        }
        content.addView(label("Keselamatan: gunakan alat ukur sesuai rating. Hindari hubungan singkat baterai dan jangan melewati proteksi BMS.", 12f, muted).apply {
            setPadding(4, dp(14), 4, dp(20))
        })
        scroll.addView(content)
        page.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page, dashboard = true)
    }

    private fun showDiagnosis() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(pageColor)
        }
        page.addView(topBar("Diagnosis Kerusakan"))
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18))
        }
        content.addView(label("Pilih gejala kendaraan", 20f, dark, true))
        content.addView(label("Pilih gejala yang paling mendekati kondisi kendaraan. Hasil ini adalah panduan pemeriksaan awal, bukan kepastian kerusakan.", 14f, muted).apply {
            setPadding(0, dp(6), 0, dp(18))
        })
        content.addView(label("Jenis kendaraan", 14f, dark, true))
        val vehicle = spinner(listOf("Sepeda listrik", "Motor listrik"))
        content.addView(vehicle, marginParams(bottom = 16))
        content.addView(label("Gejala utama", 14f, dark, true))
        val symptoms = listOf(
            "Kendaraan tidak menyala",
            "Kendaraan menyala tetapi tidak berjalan",
            "Tenaga atau kecepatan melemah",
            "Jalan tersendat atau tenaga putus-putus",
            "Baterai tidak mengisi daya",
            "Indikator baterai tidak normal"
        )
        val symptom = spinner(symptoms)
        content.addView(symptom, marginParams(bottom = 16))
        val result = TextView(this).apply {
            text = "Hasil pemeriksaan akan muncul di bagian ini."
            textSize = 14f
            setTextColor(muted)
            setPadding(dp(14))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        val analyze = Button(this).apply {
            text = "Analisis Gejala"
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(green)
            isAllCaps = false
            setOnClickListener {
                result.text = diagnosisResult(symptom.selectedItemPosition, vehicle.selectedItem.toString())
                result.setTextColor(dark)
            }
        }
        content.addView(analyze, marginParams(bottom = 14))
        content.addView(label("HASIL & LANGKAH PEMERIKSAAN", 12f, green, true).apply {
            setPadding(0, dp(8), 0, dp(8))
        })
        content.addView(result)
        content.addView(label("Peringatan keselamatan", 13f, 0xFF9A5B00.toInt(), true).apply {
            setPadding(0, dp(18), 0, dp(5))
        })
        content.addView(label("Matikan kendaraan sebelum memeriksa konektor. Jangan menghubung-singkat terminal baterai, membuka baterai bertegangan tinggi tanpa kompetensi, atau melewati proteksi BMS.", 13f, muted))
        scroll.addView(content)
        page.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }

    private fun diagnosisResult(index: Int, vehicle: String): String {
        val title = when (index) {
            0 -> "Kendaraan tidak menyala"
            1 -> "Menyala tetapi tidak berjalan"
            2 -> "Tenaga atau kecepatan melemah"
            3 -> "Jalan tersendat atau tenaga putus-putus"
            4 -> "Baterai tidak mengisi daya"
            else -> "Indikator baterai tidak normal"
        }
        val checks = when (index) {
            0 -> listOf("Periksa posisi sakelar utama dan kunci kontak.", "Amati indikator baterai dan kondisi konektor luar.", "Periksa sekring hanya setelah sumber daya dimatikan; ganti dengan rating yang sama.", "Jika tetap mati, minta teknisi memeriksa jalur daya dan BMS.")
            1 -> listOf("Pastikan standar samping atau sakelar rem tidak sedang mengaktifkan pemutus motor.", "Periksa konektor throttle dan kabel yang terlihat.", "Amati apakah ada kode error pada display.", "Jangan menjumper kabel untuk memaksa motor berputar.")
            2 -> listOf("Catat tegangan baterai saat diam dan saat digunakan dengan alat ukur yang sesuai.", "Periksa tekanan ban, beban, dan hambatan mekanis roda.", "Periksa konektor baterai dan motor dari kelonggaran atau panas berlebih.", "Pemeriksaan kapasitas baterai dan arus controller sebaiknya dilakukan teknisi.")
            3 -> listOf("Hentikan penggunaan bila konektor terasa panas atau tercium bau terbakar.", "Periksa konektor luar, kabel terjepit, dan kondisi throttle.", "Catat apakah gejala muncul saat menanjak atau saat baterai melemah.", "Sensor Hall, fase motor, dan controller perlu diuji dengan prosedur serta alat yang sesuai.")
            4 -> listOf("Pastikan stopkontak dan adaptor sesuai spesifikasi kendaraan.", "Periksa kabel dan konektor charger dari kerusakan fisik.", "Amati lampu indikator charger tanpa membuka casing.", "Hentikan pengisian bila baterai menggembung, panas tidak wajar, berbau, atau mengeluarkan suara.")
            else -> listOf("Bandingkan indikator dengan tegangan baterai yang diukur teknisi.", "Periksa konektor display dan kabel sensor yang terlihat.", "Catat perubahan indikator saat charger dilepas dan dipasang.", "Jangan menyimpulkan kondisi setiap sel hanya dari indikator panel.")
        }
        return buildString {
            append("Gejala: ").append(title).append("\nJenis kendaraan: ").append(vehicle)
            append("\n\nKemungkinan area pemeriksaan:")
            checks.forEachIndexed { i, item -> append("\n").append(i + 1).append(". ").append(item) }
            append("\n\nJika ditemukan kabel meleleh, asap, bau terbakar, baterai menggembung, atau panas berlebih, hentikan penggunaan dan jauhkan dari bahan mudah terbakar.")
        }
    }

    private fun showBatteryCheck() {
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pageColor) }
        page.addView(topBar("Pemeriksaan Baterai & BMS"))
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18)) }
        content.addView(label("Pemeriksaan dasar baterai", 20f, dark, true))
        content.addView(label("Pilih jumlah grup seri dan masukkan tegangan pack hasil pengukuran.", 14f, muted))
        val series = spinner(listOf("10S", "13S", "14S", "16S", "20S", "Tidak diketahui"))
        content.addView(series, marginParams(bottom = 12))
        val voltage = EditText(this).apply { hint = "Tegangan pack (Volt), contoh 48.5"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL; setSingleLine(true) }
        content.addView(voltage, marginParams(bottom = 12))
        val result = label("Hasil hitungan akan tampil di sini.", 14f, muted)
        val button = Button(this).apply { text = "Hitung rata-rata per grup seri"; isAllCaps = false; setOnClickListener {
            val v = voltage.text.toString().trim().replace(",", ".").toDoubleOrNull()
            val s = series.selectedItem.toString().substringBefore("S").toIntOrNull()
            result.text = when {
                v == null || !v.isFinite() || v !in 1.0..200.0 -> "Masukkan tegangan pack antara 1 sampai 200 Volt. Gunakan titik atau koma untuk desimal."
                s == null -> "Jumlah seri tidak diketahui. Periksa label baterai atau dokumentasi pabrikan sebelum menghitung."
                else -> "Tegangan pack: " + v + " V\\nJumlah seri: " + s + "S\\nRata-rata aritmetika: " + String.format(Locale.getDefault(), "%.2f", v / s) + " V per grup seri.\\n\\nIni bukan nilai tiap sel dan bukan penentu kesehatan baterai. Bandingkan dengan spesifikasi pabrikan."
            }
            result.setTextColor(dark)
        } }
        content.addView(button, marginParams(bottom = 12))
        content.addView(result, marginParams(bottom = 16))
        content.addView(label("Checklist pemeriksaan luar", 17f, dark, true))
        listOf("Casing tidak retak atau menggembung.", "Tidak ada bau, asap, kebocoran, atau panas tidak wajar.", "Konektor luar bersih, kering, dan tidak meleleh.", "Charger sesuai spesifikasi baterai.").forEach { item ->
            val row = label("□  " + item, 14f, dark).apply { setPadding(0, dp(9), 0, dp(9)); setOnClickListener { text = if (text.startsWith("□")) text.replaceFirst(Regex("□"), "☑") else text.replaceFirst(Regex("☑"), "□") } }
            content.addView(row)
        }
        content.addView(label("Keselamatan BMS", 16f, 0xFF9A5B00.toInt(), true).apply { setPadding(0, dp(16), 0, dp(6)) })
        content.addView(label("Jangan membuka pack, menjumper BMS, atau menghubung-singkat kabel balance. Pemeriksaan internal hanya untuk teknisi kompeten dengan APD dan alat yang sesuai. Jika baterai menggembung, berasap, bocor, berbau, atau panas tidak normal, hentikan penggunaan dan pengisian.", 13f, muted))
        val scroll = ScrollView(this).apply { addView(content) }
        page.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }


    private fun showControllerCheck() {
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pageColor) }
        page.addView(topBar("Controller & Kelistrikan"))
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18)) }
        content.addView(label("Pemeriksaan sistem kontrol", 20f, dark, true))
        content.addView(label("Pilih gejala untuk mendapatkan urutan pemeriksaan luar yang aman. Hasil bukan vonis komponen rusak.", 14f, muted).apply { setPadding(0, dp(6), 0, dp(16)) })
        content.addView(label("Jenis kendaraan", 14f, dark, true))
        val vehicle = spinner(listOf("Sepeda listrik", "Motor listrik"))
        content.addView(vehicle, marginParams(bottom = 14))
        content.addView(label("Gejala", 14f, dark, true))
        val symptoms = listOf("Throttle tidak merespons", "Motor terputus saat tuas gas dilepas/ditekan", "Motor tersendat atau bergetar", "Kendaraan tidak mau jalan setelah tuas rem digunakan", "Display menampilkan kode error", "Kabel atau konektor terasa panas")
        val symptom = spinner(symptoms)
        content.addView(symptom, marginParams(bottom = 14))
        val result = label("Hasil pemeriksaan akan tampil di sini.", 14f, muted).apply { setPadding(dp(14)); setBackgroundColor(0xFFFFFFFF.toInt()) }
        content.addView(Button(this).apply {
            text = "Tampilkan langkah pemeriksaan"; isAllCaps = false; setTextColor(0xFFFFFFFF.toInt()); setBackgroundColor(green)
            setOnClickListener { result.text = controllerResult(symptom.selectedItemPosition, vehicle.selectedItem.toString()); result.setTextColor(dark) }
        }, marginParams(bottom = 12))
        content.addView(result)
        content.addView(label("Checklist pemeriksaan luar", 17f, dark, true).apply { setPadding(0, dp(18), 0, dp(6)) })
        listOf("Kabel tidak terkelupas, terjepit, atau tertarik.", "Konektor luar kering, rapat, dan tidak berubah warna.", "Tuas throttle kembali ke posisi awal tanpa tersangkut.", "Tuas rem kembali normal dan tidak tertahan.", "Catat kode error persis seperti yang tampil.").forEach { item ->
            content.addView(label("□  " + item, 14f, dark).apply {
                setPadding(0, dp(9), 0, dp(9))
                setOnClickListener { text = if (text.startsWith("□")) text.replaceFirst(Regex("□"), "☑") else text.replaceFirst(Regex("☑"), "□") }
            })
        }
        content.addView(label("Peringatan keselamatan", 16f, 0xFF9A5B00.toInt(), true).apply { setPadding(0, dp(16), 0, dp(6)) })
        content.addView(label("Matikan kendaraan sebelum memeriksa konektor. Jangan menjumper sakelar rem, menghubung-singkat kabel fase atau Hall, maupun menguji output controller tanpa prosedur pabrikan, alat yang sesuai, dan kompetensi teknisi.", 13f, muted))
        page.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }

    private fun controllerResult(index: Int, vehicle: String): String {
        val steps = when (index) {
            0 -> listOf("Pastikan display menyala dan tidak menampilkan kode error.", "Periksa tuas throttle secara visual; pastikan tidak macet dan kembali ke posisi awal.", "Periksa konektor throttle dan kabel luarnya saat kendaraan dimatikan.", "Jika tetap tidak merespons, teknisi perlu menguji sinyal throttle sesuai spesifikasi pabrikan.")
            1 -> listOf("Catat kapan gejala muncul dan apakah berkaitan dengan posisi tuas gas.", "Periksa kabel luar dan konektor dari kelonggaran atau kerusakan.", "Periksa apakah tuas throttle bergerak halus dan kembali normal.", "Pemeriksaan sensor Hall, suplai, dan controller memerlukan alat ukur serta diagram model kendaraan.")
            2 -> listOf("Hentikan penggunaan bila muncul suara, getaran, atau panas tidak wajar.", "Periksa konektor motor dan kabel luar saat daya dimatikan.", "Catat apakah gejala muncul sejak awal atau setelah kendaraan panas.", "Sensor Hall, kabel fase, dan controller perlu diuji teknisi dengan prosedur pabrikan; jangan menukar atau men-short kabel.")
            3 -> listOf("Pastikan tuas rem kembali bebas dan tidak tertahan secara mekanis.", "Periksa kondisi kabel dan konektor sensor rem dari luar.", "Periksa indikator rem atau kode error pada display.", "Jangan menjumper sensor rem untuk mengakali pemutus motor; minta teknisi menguji sakelar sesuai diagram.")
            4 -> listOf("Catat kode error lengkap, termasuk angka dan huruf.", "Foto atau tulis kode sebelum mematikan kendaraan.", "Periksa konektor display yang terlihat saat daya dimatikan.", "Cocokkan kode dengan buku servis untuk merek dan model yang tepat.")
            else -> listOf("Matikan kendaraan dan jangan lanjutkan perjalanan.", "Jangan sentuh konektor yang sangat panas atau meleleh.", "Jauhkan kendaraan dari bahan mudah terbakar bila ada bau terbakar atau asap.", "Minta teknisi memeriksa sambungan, ukuran kabel, arus, dan rating komponen.")
        }
        return buildString {
            append("Kendaraan: ").append(vehicle).append("\nLangkah pemeriksaan awal:")
            steps.forEachIndexed { i, step -> append("\n").append(i + 1).append(". ").append(step) }
            append("\n\nJika ada asap, bau terbakar, kabel meleleh, atau panas berlebih, hentikan penggunaan.")
        }
    }


    private fun showBldcGuide() {
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pageColor) }
        page.addView(topBar("Motor BLDC & Sensor Hall"))
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18)) }
        content.addView(label("Panduan pemeriksaan motor BLDC", 20f, dark, true))
        content.addView(label("Pilih tipe motor dan gejala. Panduan ini berfokus pada pemeriksaan visual dan mekanis tanpa membuka motor atau menghubung-singkat kabel.", 14f, muted).apply { setPadding(0, dp(6), 0, dp(16)) })
        content.addView(label("Tipe motor", 14f, dark, true))
        val type = spinner(listOf("Hub motor / dinamo roda", "Mid-drive / motor tengah", "Tidak diketahui"))
        content.addView(type, marginParams(bottom = 14))
        content.addView(label("Gejala", 14f, dark, true))
        val symptoms = listOf("Roda terasa berat saat didorong", "Motor berdengung tetapi roda tidak berputar", "Motor bergetar atau tersendat", "Tenaga motor lemah", "Motor cepat panas atau berbunyi kasar", "Kabel motor atau konektor rusak")
        val symptom = spinner(symptoms)
        content.addView(symptom, marginParams(bottom = 14))
        val result = label("Pilih gejala lalu tekan tombol untuk melihat langkah pemeriksaan.", 14f, muted).apply { setPadding(dp(14)); setBackgroundColor(0xFFFFFFFF.toInt()) }
        content.addView(Button(this).apply {
            text = "Analisis motor"; isAllCaps = false; setTextColor(0xFFFFFFFF.toInt()); setBackgroundColor(green)
            setOnClickListener { result.text = bldcResult(type.selectedItem.toString(), symptom.selectedItemPosition); result.setTextColor(dark) }
        }, marginParams(bottom = 12))
        content.addView(result)
        content.addView(label("Pengenalan kabel motor BLDC", 17f, dark, true).apply { setPadding(0, dp(18), 0, dp(6)) })
        content.addView(label("Pada banyak motor BLDC, tiga kabel fase berukuran lebih besar sering diberi warna kuning, hijau, dan biru. Sensor Hall pada motor yang menggunakannya biasanya memiliki kabel suplai, ground, dan tiga sinyal. Warna kabel dan susunan pin tidak universal; selalu cocokkan dengan diagram servis model kendaraan.", 13f, muted))
        content.addView(label("Checklist visual & mekanis", 17f, dark, true).apply { setPadding(0, dp(18), 0, dp(6)) })
        listOf("Kabel keluar motor tidak terkelupas atau terjepit.", "Konektor fase dan sensor tidak meleleh atau korosi.", "Roda dapat diputar dengan tangan saat kendaraan mati dan aman diangkat.", "Tidak terdengar gesekan atau bunyi bearing yang kasar.", "Tidak ada bekas air atau kerusakan pada kabel poros.").forEach { item ->
            content.addView(label("□  " + item, 14f, dark).apply {
                setPadding(0, dp(9), 0, dp(9))
                setOnClickListener { text = if (text.startsWith("□")) text.replaceFirst(Regex("□"), "☑") else text.replaceFirst(Regex("☑"), "□") }
            })
        }
        content.addView(label("Peringatan keselamatan", 16f, 0xFF9A5B00.toInt(), true).apply { setPadding(0, dp(16), 0, dp(6)) })
        content.addView(label("Matikan kendaraan dan lepaskan sumber daya sesuai prosedur pabrikan sebelum memeriksa konektor. Jangan menyatukan kabel fase, menjumper kabel Hall, memutar motor dengan alat secara paksa, atau menguji rangkaian hidup tanpa alat dan prosedur yang benar. Pengujian Hall dan fase memerlukan diagram pin serta alat ukur yang sesuai.", 13f, muted))
        page.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }

    private fun bldcResult(type: String, index: Int): String {
        val steps = when (index) {
            0 -> listOf("Pastikan rem tidak menahan roda dan kendaraan sudah aman ditopang.", "Periksa apakah ada gesekan kampas rem, ban, atau bagian mekanis lain.", "Jika roda tetap berat saat motor terisolasi sesuai prosedur servis, teknisi perlu memeriksa bearing dan kemungkinan hambatan internal motor.", "Jangan memaksa roda berputar menggunakan throttle saat kendaraan ditopang.")
            1 -> listOf("Hentikan percobaan throttle berulang untuk mencegah panas pada controller atau motor.", "Periksa konektor luar dan kabel poros dari kerusakan saat daya dimatikan.", "Pastikan roda tidak terkunci oleh rem atau hambatan mekanis.", "Pemeriksaan urutan fase dan sinyal Hall harus mengikuti diagram model; jangan mencoba kombinasi kabel secara acak.")
            2 -> listOf("Periksa roda, dudukan motor, dan bagian mekanis yang mungkin longgar.", "Periksa kabel dan konektor motor dari tarikan atau panas.", "Catat apakah getaran muncul sejak awal atau hanya saat beban tinggi.", "Teknisi dapat memeriksa sensor Hall dan rangkaian fase memakai alat serta prosedur pabrikan.")
            3 -> listOf("Periksa tekanan ban, beban, dan hambatan roda.", "Amati kondisi baterai dan catat tegangan sesuai spesifikasi pengukuran.", "Periksa konektor luar motor dan baterai saat kendaraan dimatikan.", "Pemeriksaan arus controller dan kondisi lilitan motor perlu dilakukan teknisi.")
            4 -> listOf("Hentikan penggunaan bila motor sangat panas, berbau, atau mengeluarkan suara tidak normal.", "Periksa apakah roda atau rem menimbulkan hambatan mekanis.", "Periksa area luar motor dan konektor tanpa membuka unit.", "Bearing, lilitan, dan isolasi motor harus diperiksa teknisi dengan prosedur yang sesuai.")
            else -> listOf("Matikan kendaraan sebelum menyentuh konektor.", "Periksa isolasi kabel, pin konektor, dan area kabel yang keluar dari poros.", "Jangan gunakan konektor yang meleleh, terbakar, atau kemasukan air.", "Ganti komponen hanya berdasarkan diagram dan spesifikasi pabrikan.")
        }
        return buildString {
            append("Tipe motor: ").append(type).append("\nLangkah pemeriksaan awal:")
            steps.forEachIndexed { i, step -> append("\n").append(i + 1).append(". ").append(step) }
            append("\n\nCatatan: warna kabel bukan standar universal. Pastikan identifikasi pin dari diagram model yang tepat.")
        }
    }


    private fun showWiringGuide() {
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pageColor) }
        page.addView(topBar("Diagram Kabel & Konektor"))
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18)) }
        content.addView(label("Referensi jalur kelistrikan", 20f, dark, true))
        content.addView(label("Pilih bagian sistem untuk melihat alur fungsi dan pemeriksaan konektornya. Ini diagram konsep umum, bukan pinout untuk semua merek.", 14f, muted).apply { setPadding(0, dp(6), 0, dp(16)) })
        val systems = listOf("Jalur daya utama", "Throttle / gas", "Sensor rem", "Motor BLDC & Hall", "Display dan komunikasi")
        val selection = spinner(systems)
        content.addView(selection, marginParams(bottom = 12))
        val result = label("Diagram dan penjelasan akan tampil di sini.", 14f, dark).apply { setPadding(dp(14)); setBackgroundColor(0xFFFFFFFF.toInt()) }
        content.addView(Button(this).apply {
            text = "Tampilkan diagram"; isAllCaps = false; setTextColor(0xFFFFFFFF.toInt()); setBackgroundColor(green)
            setOnClickListener { result.text = wiringDescription(selection.selectedItemPosition) }
        }, marginParams(bottom = 12))
        content.addView(result)
        content.addView(label("Cara membaca diagram", 17f, dark, true).apply { setPadding(0, dp(18), 0, dp(6)) })
        content.addView(label("Ikuti arah panah dari sumber menuju beban atau modul. Identifikasi konektor dari label, jumlah pin, bentuk rumah konektor, dan diagram servis kendaraan. Jangan hanya mengandalkan warna kabel.", 13f, muted))
        content.addView(label("Checklist sebelum melepas konektor", 17f, dark, true).apply { setPadding(0, dp(18), 0, dp(6)) })
        listOf("Matikan kendaraan dan charger.", "Lepaskan baterai sesuai prosedur pabrikan jika dapat dilepas dengan aman.", "Foto posisi konektor sebelum dibongkar.", "Periksa pin bengkok, korosi, air, dan bekas panas.", "Pastikan konektor terpasang kembali pada pasangan yang benar.").forEach { item ->
            content.addView(label("□  " + item, 14f, dark).apply {
                setPadding(0, dp(9), 0, dp(9))
                setOnClickListener { text = if (text.startsWith("□")) text.replaceFirst(Regex("□"), "☑") else text.replaceFirst(Regex("☑"), "□") }
            })
        }
        content.addView(label("Penting", 16f, 0xFF9A5B00.toInt(), true).apply { setPadding(0, dp(16), 0, dp(6)) })
        content.addView(label("Susunan pin, tegangan, warna kabel, dan protokol komunikasi berbeda antar produsen. Jangan menyuntikkan tegangan ke pin yang belum teridentifikasi, jangan mengukur resistansi pada rangkaian yang masih bertegangan, dan jangan menjumper pin konektor.", 13f, muted))
        page.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }

    private fun wiringDescription(index: Int): String {
        return when (index) {
            0 -> "DIAGRAM KONSEP — JALUR DAYA UTAMA\n\nBaterai (+/−)\n    ↓\nSekring / proteksi sesuai desain\n    ↓\nController\n    ↓\nMotor BLDC\n\nBaterai juga dapat menyuplai display atau aksesori melalui jalur terpisah sesuai rancangan pabrikan. BMS berada di dalam sistem baterai dan tidak boleh dilewati. Periksa konektor dan rating komponen berdasarkan manual."
            1 -> "DIAGRAM KONSEP — THROTTLE\n\nThrottle (suplai, ground, sinyal)\n    ↓\nKonektor harness\n    ↓\nInput throttle controller\n    ↓\nController mengatur daya motor\n\nJumlah pin dan tegangan sinyal berbeda. Identifikasi suplai, ground, dan sinyal dari diagram model; jangan menebak pin dari warna."
            2 -> "DIAGRAM KONSEP — SENSOR REM\n\nSakelar / sensor tuas rem\n    ↓\nInput brake controller\n    ↓\nController mengurangi atau memutus penggerak motor\n\nSebagian sistem menggunakan sensor aktif atau jalur berbeda. Jangan menjumper sensor rem karena fitur ini merupakan pengaman."
            3 -> "DIAGRAM KONSEP — MOTOR BLDC & HALL\n\nController ⇄ tiga jalur fase ⇄ lilitan motor\nController ⇄ suplai / ground / sinyal Hall ⇄ sensor Hall (jika tersedia)\n\nWarna kabel dan susunan pin tidak universal. Cocokkan diagram pin pabrikan. Jangan menyatukan kabel fase atau sinyal Hall."
            else -> "DIAGRAM KONSEP — DISPLAY & KOMUNIKASI\n\nBaterai / jalur suplai aksesori\n    ↓\nController ⇄ Display\n\nKoneksi dapat berupa jalur daya dan komunikasi serial/protokol khusus. Jumlah pin dan protokol berbeda antar merek. Gunakan manual servis untuk identifikasi."
        }
    }


    private fun showTechnicianCalculator() {
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pageColor) }
        page.addView(topBar("Kalkulator Teknisi"))
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18)) }
        content.addView(label("Perhitungan kelistrikan dasar", 20f, dark, true))
        content.addView(label("Pilih rumus, masukkan dua nilai, lalu hitung. Gunakan satuan yang benar dan data spesifikasi komponen.", 14f, muted).apply { setPadding(0, dp(6), 0, dp(16)) })
        val modes = listOf("Daya listrik (W = V × A)", "Arus (A = W ÷ V)", "Tegangan (V = W ÷ A)", "Resistansi (Ω = V ÷ A)", "Energi baterai (Wh = V × Ah)", "Kapasitas (Ah = Wh ÷ V)")
        val mode = spinner(modes)
        content.addView(label("Jenis perhitungan", 14f, dark, true))
        content.addView(mode, marginParams(bottom = 14))
        val firstLabel = label("Tegangan (Volt)", 14f, dark, true)
        val first = EditText(this).apply { hint = "Contoh: 48"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED; setSingleLine(true) }
        val secondLabel = label("Arus (Ampere)", 14f, dark, true)
        val second = EditText(this).apply { hint = "Contoh: 15"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED; setSingleLine(true) }
        content.addView(firstLabel)
        content.addView(first, marginParams(bottom = 10))
        content.addView(secondLabel)
        content.addView(second, marginParams(bottom = 14))
        val result = label("Hasil perhitungan akan tampil di sini.", 15f, muted).apply { setPadding(dp(14)); setBackgroundColor(0xFFFFFFFF.toInt()) }
        fun updateFields(position: Int) {
            when (position) {
                0 -> { firstLabel.text = "Tegangan (Volt)"; first.hint = "Contoh: 48"; secondLabel.text = "Arus (Ampere)"; second.hint = "Contoh: 15" }
                1 -> { firstLabel.text = "Daya (Watt)"; first.hint = "Contoh: 500"; secondLabel.text = "Tegangan (Volt)"; second.hint = "Contoh: 48" }
                2 -> { firstLabel.text = "Daya (Watt)"; first.hint = "Contoh: 500"; secondLabel.text = "Arus (Ampere)"; second.hint = "Contoh: 10" }
                3 -> { firstLabel.text = "Tegangan (Volt)"; first.hint = "Contoh: 48"; secondLabel.text = "Arus (Ampere)"; second.hint = "Contoh: 10" }
                4 -> { firstLabel.text = "Tegangan (Volt)"; first.hint = "Contoh: 48"; secondLabel.text = "Kapasitas (Ah)"; second.hint = "Contoh: 20" }
                else -> { firstLabel.text = "Energi (Wh)"; first.hint = "Contoh: 960"; secondLabel.text = "Tegangan (Volt)"; second.hint = "Contoh: 48" }
            }
            first.text.clear()
            second.text.clear()
            result.text = "Masukkan nilai untuk menghitung."
            result.setTextColor(muted)
        }
        mode.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) { updateFields(position) }
        }
        content.addView(Button(this).apply {
            text = "Hitung"; isAllCaps = false; setTextColor(0xFFFFFFFF.toInt()); setBackgroundColor(green)
            setOnClickListener {
                val a = first.text.toString().trim().replace(",", ".").toDoubleOrNull()
                val b = second.text.toString().trim().replace(",", ".").toDoubleOrNull()
                val pos = mode.selectedItemPosition
                val answer = if (a == null || b == null || a <= 0.0 || b <= 0.0) null else when (pos) {
                    0 -> a * b
                    1, 2, 3, 5 -> if (b == 0.0) null else a / b
                    4 -> a * b
                    else -> null
                }
                if (answer == null || !answer.isFinite()) {
                    result.text = "Masukkan dua angka lebih besar dari nol dan pastikan satuannya benar."
                    result.setTextColor(0xFFB3261E.toInt())
                } else {
                    val unit = when (pos) { 0 -> "W"; 1 -> "A"; 2 -> "V"; 3 -> "Ω"; 4 -> "Wh"; else -> "Ah" }
                    val formula = when (pos) {
                        0 -> "P = V × I"
                        1 -> "I = P ÷ V"
                        2 -> "V = P ÷ I"
                        3 -> "R = V ÷ I"
                        4 -> "Energi = V × Ah"
                        else -> "Ah = Wh ÷ V"
                    }
                    result.text = "Rumus: " + formula + "\\nHasil: " + String.format(Locale.getDefault(), "%.2f", answer) + " " + unit + "\\n\\nHasil adalah perhitungan teoritis. Perhatikan efisiensi, batas arus, tegangan kerja, dan spesifikasi baterai/controller."
                    result.setTextColor(dark)
                }
            }
        }, marginParams(bottom = 12))
        content.addView(result)
        content.addView(label("Catatan teknisi", 16f, 0xFF9A5B00.toInt(), true).apply { setPadding(0, dp(18), 0, dp(6)) })
        content.addView(label("Kalkulator ini tidak mengukur kondisi baterai atau kemampuan aktual controller. Jangan menggunakan hasil hitungan untuk menaikkan batas arus, mengganti sekring dengan rating lebih besar, atau melampaui rating kabel dan komponen.", 13f, muted))
        page.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }

    private fun showErrorCodeDatabase() {
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pageColor) }
        page.addView(topBar("Database Kode Error"))
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18)) }
        content.addView(label("Pencarian kode gangguan", 20f, dark, true))
        content.addView(label("Masukkan kode yang tampil pada display. Pilih kelompok sistem bila kode hanya berupa angka.", 14f, muted).apply { setPadding(0, dp(6), 0, dp(16)) })
        val system = spinner(listOf("Semua sistem", "Baterai / BMS", "Controller", "Throttle / sensor rem", "Motor BLDC / Hall", "Display / komunikasi"))
        content.addView(label("Kelompok sistem", 14f, dark, true))
        content.addView(system, marginParams(bottom = 12))
        val code = EditText(this).apply {
            hint = "Contoh kode: E01"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            setSingleLine(true)
        }
        content.addView(label("Kode error", 14f, dark, true))
        content.addView(code, marginParams(bottom = 12))
        val result = label("Hasil pencarian akan tampil di sini.", 14f, muted).apply {
            setPadding(dp(14)); setBackgroundColor(0xFFFFFFFF.toInt())
        }
        val database = mapOf(
            "E01" to Pair("Throttle / sensor input", "Kemungkinan gangguan pada sinyal throttle, konektor, atau jalur input controller. Periksa kondisi fisik throttle dan konektor saat kendaraan dimatikan."),
            "E02" to Pair("Sensor rem / brake cut-off", "Kemungkinan input sensor rem aktif, kabel terputus, konektor bermasalah, atau sensor tidak kembali normal. Periksa gerak tuas dan konektor luar; jangan menjumper sensor."),
            "E03" to Pair("Sensor Hall motor", "Kemungkinan sinyal Hall tidak terbaca, konektor longgar, kabel rusak, atau sensor bermasalah. Pemeriksaan pin dan sinyal harus mengikuti diagram model."),
            "E04" to Pair("Proteksi arus controller", "Kemungkinan proteksi arus aktif akibat beban berlebih, hambatan mekanis, atau gangguan controller/motor. Hentikan penggunaan jika kabel atau konektor panas."),
            "E05" to Pair("Tegangan baterai rendah", "Kemungkinan tegangan pack turun di bawah ambang sistem, baterai lemah, konektor bermasalah, atau pembacaan tidak akurat. Ukur sesuai prosedur dan rating alat."),
            "E06" to Pair("Tegangan baterai terlalu tinggi", "Kemungkinan tegangan pengisian atau pack melebihi rentang yang dikenali controller. Hentikan pengisian dan cocokkan charger serta baterai dengan spesifikasi pabrikan."),
            "E07" to Pair("Jalur fase / motor", "Kemungkinan jalur fase, konektor motor, atau rangkaian penggerak mengalami gangguan. Matikan daya; jangan menukar atau menghubung-singkat kabel fase."),
            "E08" to Pair("Komunikasi display-controller", "Kemungkinan konektor komunikasi, suplai display, atau protokol tidak cocok. Periksa nomor model dan harness; jangan menyuntikkan tegangan ke pin yang belum teridentifikasi."),
            "E09" to Pair("Suhu / proteksi termal", "Kemungkinan sensor suhu mendeteksi panas berlebih pada motor, controller, atau baterai. Hentikan penggunaan dan biarkan sistem mendingin; jangan membuka pack.")
        )
        content.addView(Button(this).apply {
            text = "Cari kode"; isAllCaps = false; setTextColor(0xFFFFFFFF.toInt()); setBackgroundColor(green)
            setOnClickListener {
                val key = code.text.toString().trim().uppercase(Locale.ROOT).replace(" ", "")
                val selected = system.selectedItemPosition
                val entry = database[key]
                val relevant = when (selected) {
                    1 -> key in listOf("E05", "E06", "E09")
                    2 -> key in listOf("E04", "E07", "E09")
                    3 -> key in listOf("E01", "E02")
                    4 -> key in listOf("E03", "E07", "E09")
                    5 -> key == "E08"
                    else -> true
                }
                result.text = when {
                    key.isBlank() -> "Masukkan kode error terlebih dahulu."
                    entry == null -> "Kode $key belum tersedia pada referensi umum ini. Catat kode persis, merek, model, dan tipe display/controller. Periksa buku servis atau database resmi pabrikan."
                    !relevant -> "Kode $key tidak termasuk kelompok sistem yang dipilih. Ubah kelompok ke Semua sistem atau pilih kelompok yang sesuai."
                    else -> "Kode: $key\nKemungkinan area: ${entry.first}\n\nPenjelasan awal: ${entry.second}\n\nLangkah berikutnya: cocokkan kode dengan merek, model, tahun, dan manual servis kendaraan."
                }
                result.setTextColor(dark)
            }
        }, marginParams(bottom = 12))
        content.addView(result)
        content.addView(label("Referensi kode umum", 17f, dark, true).apply { setPadding(0, dp(18), 0, dp(6)) })
        content.addView(label(database.entries.joinToString("\n") { "${it.key} — ${it.value.first}" }, 13f, dark).apply {
            setPadding(dp(12)); setBackgroundColor(0xFFFFFFFF.toInt())
        })
        content.addView(label("Penting: kode E01–E09 di atas hanya contoh referensi generik untuk membantu triase, bukan standar universal. Arti kode dapat berbeda total antar merek, model, display, dan controller. Jangan mengganti komponen hanya berdasarkan kode ini; konfirmasi melalui manual servis pabrikan.", 13f, 0xFF9A5B00.toInt(), true).apply {
            setPadding(0, dp(16), 0, dp(6))
        })
        content.addView(label("Jika ada asap, bau terbakar, baterai menggembung, kabel meleleh, atau panas tidak wajar, hentikan penggunaan dan pengisian. Jangan melewati BMS atau sistem pengaman rem.", 13f, muted))
        page.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }

    private fun readServiceRecords(): JSONArray {
        val raw = getSharedPreferences("service_history", MODE_PRIVATE).getString("records", "[]") ?: "[]"
        return try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
    }

    private fun showServiceHistory() {
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pageColor) }
        page.addView(topBar("Riwayat Service Lokal"))
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18)) }
        content.addView(label("Catat pekerjaan service", 20f, dark, true))
        content.addView(label("Data tersimpan di perangkat ini dan dapat dibuka tanpa internet. Data tidak otomatis tersinkron ke perangkat lain.", 14f, muted).apply { setPadding(0, dp(6), 0, dp(16)) })

        fun field(hintText: String, numeric: Boolean = false) = EditText(this).apply {
            hint = hintText
            inputType = if (numeric) InputType.TYPE_CLASS_NUMBER else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            filters = arrayOf(android.text.InputFilter.LengthFilter(if (numeric) 15 else 250))
            setSingleLine(false)
            minLines = if (numeric) 1 else 2
        }
        val vehicle = spinner(listOf("Sepeda listrik", "Motor listrik"))
        val customer = field("Nama pelanggan (opsional)")
        val model = field("Merek / model kendaraan")
        val complaint = field("Keluhan pelanggan")
        val diagnosis = field("Hasil pemeriksaan / diagnosis")
        val work = field("Tindakan service yang dilakukan")
        val parts = field("Komponen / sparepart yang diganti (opsional)")
        val cost = field("Biaya service (Rupiah)", true)

        content.addView(label("Jenis kendaraan", 14f, dark, true))
        content.addView(vehicle, marginParams(bottom = 10))
        listOf(
            "Pelanggan" to customer, "Merek / model" to model, "Keluhan" to complaint,
            "Hasil diagnosis" to diagnosis, "Tindakan service" to work,
            "Sparepart" to parts, "Biaya (Rp)" to cost
        ).forEach { (title, input) ->
            content.addView(label(title, 14f, dark, true))
            content.addView(input, marginParams(bottom = 10))
        }
        content.addView(Button(this).apply {
            text = "Simpan riwayat service"; isAllCaps = false; setTextColor(0xFFFFFFFF.toInt()); setBackgroundColor(green)
            setOnClickListener {
                val complaintText = complaint.text.toString().trim()
                val workText = work.text.toString().trim()
                val modelText = model.text.toString().trim()
                val amountText = cost.text.toString().trim()
                val amount = if (amountText.isBlank()) 0L else amountText.toLongOrNull()
                model.error = if (modelText.isBlank()) "Model kendaraan wajib diisi" else null
                complaint.error = if (complaintText.isBlank()) "Keluhan wajib diisi" else null
                work.error = if (workText.isBlank()) "Tindakan service wajib diisi" else null
                cost.error = if (amountText.isNotBlank() && (amount == null || amount < 0L)) "Masukkan angka Rupiah tanpa titik/koma" else null
                if (modelText.isBlank() || complaintText.isBlank() || workText.isBlank()) {
                    android.widget.Toast.makeText(this@MainActivity, "Lengkapi model kendaraan, keluhan, dan tindakan service.", android.widget.Toast.LENGTH_LONG).show()
                } else if (amount == null || amount < 0L) {
                    android.widget.Toast.makeText(this@MainActivity, "Biaya harus berupa angka Rupiah bulat tanpa titik atau koma.", android.widget.Toast.LENGTH_LONG).show()
                } else {
                    val records = readServiceRecords()
                    val record = JSONObject().apply {
                        put("id", System.currentTimeMillis().toString())
                        put("date", SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date()))
                        put("vehicle", vehicle.selectedItem.toString())
                        put("customer", customer.text.toString().trim())
                        put("model", modelText)
                        put("complaint", complaintText)
                        put("diagnosis", diagnosis.text.toString().trim())
                        put("work", workText)
                        put("parts", parts.text.toString().trim())
                        put("cost", amount)
                    }
                    records.put(record)
                    getSharedPreferences("service_history", MODE_PRIVATE).edit().putString("records", records.toString()).apply()
                    android.widget.Toast.makeText(this@MainActivity, "Riwayat service tersimpan di perangkat.", android.widget.Toast.LENGTH_SHORT).show()
                    showServiceHistory()
                }
            }
        }, marginParams(bottom = 18))

        content.addView(label("CATATAN TERSIMPAN", 12f, green, true).apply { setPadding(0, dp(8), 0, dp(8)) })
        val records = readServiceRecords()
        if (records.length() == 0) {
            content.addView(label("Belum ada riwayat service. Catatan yang disimpan akan muncul di sini.", 14f, muted))
        } else {
            for (i in records.length() - 1 downTo 0) {
                val item = records.optJSONObject(i) ?: continue
                val card = MaterialCardView(this).apply {
                    radius = dp(12).toFloat()
                    cardElevation = dp(1).toFloat()
                    setCardBackgroundColor(0xFFFFFFFF.toInt())
                    strokeWidth = dp(1)
                    strokeColor = 0xFFE7ECE9.toInt()
                    layoutParams = marginParams(10)
                }
                val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14)) }
                details.addView(label(item.optString("model"), 16f, dark, true))
                details.addView(label(item.optString("date") + " • " + item.optString("vehicle"), 12f, muted).apply { setPadding(0, dp(3), 0, dp(8)) })
                details.addView(label("Keluhan: " + item.optString("complaint"), 13f, dark))
                details.addView(label("Tindakan: " + item.optString("work"), 13f, dark).apply { setPadding(0, dp(4), 0, dp(4)) })
                if (item.optString("diagnosis").isNotBlank()) details.addView(label("Diagnosis: " + item.optString("diagnosis"), 13f, muted))
                if (item.optString("parts").isNotBlank()) details.addView(label("Sparepart: " + item.optString("parts"), 13f, muted))
                details.addView(label("Pelanggan: " + item.optString("customer").ifBlank { "—" }, 13f, muted))
                details.addView(label("Biaya: Rp " + String.format(Locale("id", "ID"), "%,d", item.optLong("cost")).replace(',', '.'), 13f, green, true).apply { setPadding(0, dp(6), 0, dp(4)) })
                details.addView(Button(this).apply {
                    text = "Hapus catatan"; isAllCaps = false
                    setOnClickListener {
                        androidx.appcompat.app.AlertDialog.Builder(this@MainActivity)
                            .setTitle("Hapus riwayat?")
                            .setMessage("Catatan service ini akan dihapus dari perangkat.")
                            .setNegativeButton("Batal", null)
                            .setPositiveButton("Hapus") { _, _ ->
                                val current = readServiceRecords()
                                val updated = JSONArray()
                                for (j in 0 until current.length()) {
                                    val candidate = current.optJSONObject(j)
                                    if (candidate?.optString("id") != item.optString("id")) updated.put(candidate)
                                }
                                getSharedPreferences("service_history", MODE_PRIVATE).edit().putString("records", updated.toString()).apply()
                                showServiceHistory()
                            }.show()
                    }
                })
                card.addView(details)
                content.addView(card)
            }
        }
        content.addView(label("Catatan penyimpanan: data riwayat tersimpan lokal pada aplikasi. Menghapus data aplikasi atau memasang ulang tanpa backup dapat menghilangkan catatan. Fitur ekspor/cadangan dan sinkronisasi antarperangkat belum tersedia.", 12f, muted).apply { setPadding(0, dp(14), 0, dp(20)) })
        page.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }

    private fun showPage(view: android.view.View, dashboard: Boolean = false) {
        isDashboardVisible = dashboard
        setContentView(view)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (isDashboardVisible) {
            super.onBackPressed()
        } else {
            showDashboard()
        }
    }

    private fun topBar(title: String): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12))
            setBackgroundColor(green)
        }
        val back = Button(this).apply {
            text = "‹"
            textSize = 25f
            isAllCaps = false
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            setOnClickListener { showDashboard() }
        }
        bar.addView(back, LinearLayout.LayoutParams(dp(48), dp(48)))
        bar.addView(label(title, 18f, 0xFFFFFFFF.toInt(), true))
        return bar
    }

    private fun spinner(items: List<String>) = Spinner(this).apply {
        adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, items)
        setBackgroundColor(0xFFFFFFFF.toInt())
    }

    private fun marginParams(bottom: Int) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = dp(bottom) }

    private fun moduleCard(number: String, title: String, description: String): MaterialCardView {
        val card = MaterialCardView(this).apply {
            radius = dp(14).toFloat()
            cardElevation = dp(1).toFloat()
            setCardBackgroundColor(0xFFFFFFFF.toInt())
            strokeWidth = dp(1)
            strokeColor = 0xFFE7ECE9.toInt()
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(10)
            }
            setOnClickListener {
                if (title == "Diagnosis Kerusakan") showDiagnosis()
                else if (title == "Pemeriksaan Baterai") showBatteryCheck()
                else if (title == "Controller & Kelistrikan") showControllerCheck()
                else if (title == "Motor BLDC") showBldcGuide()
                else if (title == "Diagram Kabel") showWiringGuide()
                else if (title == "Kalkulator Teknisi") showTechnicianCalculator()
                else if (title == "Kode Error") showErrorCodeDatabase()
                else if (title == "Riwayat Service") showServiceHistory()
                else if (title == "Koneksi Sensor") showSensorConnection()
                else showModuleInfo(title, description)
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

    private fun showSensorConnection() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(pageColor)
        }
        page.addView(topBar("Koneksi Sensor"))
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18))
        }
        content.addView(label("Pemantauan sensor kendaraan", 20f, dark, true))
        content.addView(label("Hubungkan aplikasi ke modul ESP32 melalui Bluetooth Low Energy (BLE). Pembacaan nyata hanya muncul setelah perangkat yang sesuai terhubung.", 14f, muted).apply {
            setPadding(0, dp(6), 0, dp(14))
        })
        val status = label("Status: belum terhubung ke perangkat sensor", 14f, muted, true).apply {
            setPadding(dp(12))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        content.addView(status, marginParams(bottom = 10))
        val mode = label("MODE: MENUNGGU PERANGKAT", 12f, green, true).apply {
            setPadding(0, dp(4), 0, dp(10))
        }
        content.addView(mode)
        val readings = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        val readingViews = linkedMapOf<String, TextView>()
        fun addReading(key: String, title: String, unit: String) {
            readings.addView(label(title, 12f, muted))
            val value = label(if (unit.isBlank()) "—" else "— $unit", 19f, dark, true).apply { setPadding(0, dp(2), 0, dp(12)) }
            readingViews[key] = value
            readings.addView(value)
        }
        addReading("voltage", "Tegangan baterai", "V")
        addReading("current", "Arus", "A")
        addReading("temperature", "Suhu sensor", "°C")
        addReading("rpm", "Kecepatan motor", "RPM")
        addReading("hall", "Sinyal Hall", "")
        content.addView(readings, marginParams(bottom = 12))

        val devices = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; tag = mutableSetOf<String>() }
        content.addView(label("PERANGKAT DITEMUKAN", 12f, green, true).apply { setPadding(0, dp(8), 0, dp(6)) })
        content.addView(devices, marginParams(bottom = 10))

        lateinit var manager: SensorBleManager
        manager = SensorBleManager(this, object : SensorBleManager.Listener {
            override fun onStatus(message: String) {
                runOnUiThread {
                    status.text = "Status: $message"
                    if (message.contains("Menunggu data") || message.contains("Terhubung")) {
                        mode.text = "MODE: BLUETOOTH LANGSUNG"
                        mode.setTextColor(green)
                    }
                    if (message.contains("terputus")) {
                        mode.text = "MODE: MENUNGGU PERANGKAT"
                        mode.setTextColor(muted)
                    }
                }
            }

            override fun onDeviceFound(device: BluetoothDevice, displayName: String) {
                runOnUiThread {
                    val address = try { device.address } catch (_: SecurityException) { return@runOnUiThread }
                    @Suppress("UNCHECKED_CAST")
                    val known = devices.tag as MutableSet<String>
                    if (known.add(address)) {
                        devices.addView(Button(this@MainActivity).apply {
                            text = "$displayName • $address"
                            isAllCaps = false
                            setOnClickListener {
                                if (hasSensorBlePermissions()) manager.connect(device)
                                else requestSensorBlePermissions()
                            }
                        }, marginParams(bottom = 6))
                    }
                }
            }

            override fun onPayload(payload: String) {
                runOnUiThread {
                    try {
                        val json = JSONObject(payload)
                        fun number(key: String, unit: String): String {
                            if (!json.has(key) || json.isNull(key)) return if (unit.isBlank()) "—" else "— $unit"
                            val value = json.optDouble(key, Double.NaN)
                            if (!value.isFinite()) return if (unit.isBlank()) "—" else "— $unit"
                            return String.format(Locale.getDefault(), "%.2f", value) + if (unit.isBlank()) "" else " $unit"
                        }
                        readingViews["voltage"]?.text = number("voltage", "V")
                        readingViews["current"]?.text = number("current", "A")
                        readingViews["temperature"]?.text = number("temperature", "°C")
                        readingViews["rpm"]?.text = number("rpm", "RPM")
                        readingViews["hall"]?.text = if (json.has("hall")) json.optString("hall") else "—"
                        status.text = "Status: data sensor diterima"
                        mode.text = "MODE: BLUETOOTH LANGSUNG"
                        mode.setTextColor(green)
                    } catch (_: Exception) {
                        status.text = "Status: data diterima tetapi format JSON tidak valid"
                    }
                }
            }

            override fun onError(message: String) {
                runOnUiThread {
                    status.text = "Status: $message"
                    mode.text = "MODE: PERLU PEMERIKSAAN"
                    mode.setTextColor(0xFF9A5B00.toInt())
                }
            }
        })
        sensorBleManager?.close()
        sensorBleManager = manager

        content.addView(Button(this).apply {
            text = "Cari Perangkat ESP32"
            isAllCaps = false
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(green)
            setOnClickListener {
                devices.removeAllViews()
                devices.tag = mutableSetOf<String>()
                if (hasSensorBlePermissions()) manager.startScan()
                else {
                    sensorScanPending = true
                    requestSensorBlePermissions()
                }
            }
        }, marginParams(bottom = 8))
        content.addView(Button(this).apply {
            text = "Hentikan Pemindaian"
            isAllCaps = false
            setOnClickListener { manager.stopScan(); status.text = "Status: pemindaian dihentikan" }
        }, marginParams(bottom = 8))
        content.addView(Button(this).apply {
            text = "Putuskan Koneksi"
            isAllCaps = false
            setOnClickListener {
                manager.disconnect()
                status.text = "Status: koneksi diputus"
                mode.text = "MODE: MENUNGGU PERANGKAT"
                mode.setTextColor(muted)
                readingViews.values.forEach { it.text = "—" }
            }
        }, marginParams(bottom = 12))

        var simulated = false
        content.addView(Button(this).apply {
            text = "Coba Mode Simulasi"
            isAllCaps = false
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(green)
            setOnClickListener {
                simulated = !simulated
                if (simulated) {
                    manager.stopScan()
                    manager.disconnect()
                    readingViews["voltage"]?.text = "48,60 V"
                    readingViews["current"]?.text = "3,20 A"
                    readingViews["temperature"]?.text = "32,00 °C"
                    readingViews["rpm"]?.text = "185,00 RPM"
                    readingViews["hall"]?.text = "Terdeteksi (simulasi)"
                    status.text = "Status: contoh data — bukan pembacaan sensor"
                    mode.text = "MODE: SIMULASI"
                    mode.setTextColor(0xFF9A5B00.toInt())
                    text = "Hentikan Mode Simulasi"
                } else {
                    readingViews.values.forEach { it.text = "—" }
                    status.text = "Status: belum terhubung ke perangkat sensor"
                    mode.text = "MODE: MENUNGGU PERANGKAT"
                    mode.setTextColor(green)
                    text = "Coba Mode Simulasi"
                }
            }
        }, marginParams(bottom = 12))
        content.addView(label("Format data ESP32", 16f, dark, true).apply { setPadding(0, dp(8), 0, dp(6)) })
        content.addView(label("Layanan BLE: 0000FFE0-0000-1000-8000-00805F9B34FB\nKarakteristik notifikasi: 0000FFE1-0000-1000-8000-00805F9B34FB\nPayload: satu objek JSON per notifikasi dengan voltage, current, temperature, rpm, dan hall.", 12f, muted))
        content.addView(label("Catatan keselamatan", 15f, 0xFF9A5B00.toInt(), true).apply { setPadding(0, dp(16), 0, dp(6)) })
        content.addView(label("Mode simulasi bukan hasil pengukuran. Sensor tegangan dan arus wajib memakai modul dengan rating serta proteksi/isolasi yang benar. Jangan sambungkan pin ESP32 langsung ke baterai traksi. Pemindaian hanya menemukan perangkat yang mengiklankan UUID layanan di atas.", 13f, muted))
        page.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        showPage(page)
    }

    private fun hasSensorBlePermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestSensorBlePermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        requestPermissions(permissions, 7102)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 7102) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                if (sensorScanPending) sensorBleManager?.startScan()
            } else {
                android.widget.Toast.makeText(this, "Izin Bluetooth diperlukan untuk mencari perangkat sensor.", android.widget.Toast.LENGTH_LONG).show()
            }
            sensorScanPending = false
        }
    }

    override fun onDestroy() {
        sensorBleManager?.close()
        sensorBleManager = null
        super.onDestroy()
    }

    private fun showModuleInfo(title: String, description: String) {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(pageColor)
        }
        page.addView(topBar(title))
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20))
        }
        content.addView(label(title, 21f, dark, true))
        content.addView(label(description, 14f, muted).apply { setPadding(0, dp(8), 0, dp(14)) })
        content.addView(label("Modul ini masuk dalam tahapan pengembangan berikutnya. Materi akan dibuat bertahap dan dapat digunakan secara offline.", 14f, dark))
        page.addView(content)
        showPage(page)
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
