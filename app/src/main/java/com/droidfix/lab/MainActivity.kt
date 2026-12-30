package com.droidfix.lab

import android.app.*
import android.content.*
import android.graphics.Color
import android.net.*
import android.net.wifi.WifiManager
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private val bg = Color.rgb(8, 13, 18)
    private val panel = Color.rgb(18, 27, 34)
    private val mint = Color.rgb(24, 183, 165)
    private val gold = Color.rgb(217, 182, 111)
    private lateinit var root: LinearLayout
    private val pickImage = 701
    private val handler = Handler(Looper.getMainLooper())
    private var selectedImageUri: Uri? = null
    private var selectedImageLabel = "कोई चित्र नहीं चुना"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        home()
        checkUpdate(false)
    }

    private fun base(title: String, subtitle: String? = null) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 24)
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        text(root, "DROID FIX LIVE", 12, mint, true)
        text(root, title, 27, Color.WHITE, true)
        if (subtitle != null) text(root, subtitle, 14, 0xFF9EADB8.toInt())
    }

    private fun text(parent: LinearLayout, value: String, size: Int, color: Int, bold: Boolean = false) {
        parent.addView(TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 5, 0, 8)
        })
    }

    private fun button(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label; isAllCaps = false
            setTextColor(Color.WHITE); backgroundTintList = android.content.res.ColorStateList.valueOf(panel)
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 7; bottomMargin = 4 })
    }

    private fun card(title: String, detail: String, action: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(16, 12, 16, 10); setBackgroundColor(panel)
        }
        text(box, title, 18, Color.WHITE, true)
        text(box, detail, 13, 0xFFB2BEC7.toInt())
        box.setOnClickListener { action() }
        root.addView(box, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 9; bottomMargin = 3 })
    }

    private fun home() {
        base("Android Repair Desk", "समस्या पहचानें • सुरक्षित निर्देश पाएँ • अपने फ़ोन के अनुसार समाधान")
        text(root, "आपका उपकरण", 18, gold, true)
        text(root, "${Build.MANUFACTURER} ${Build.MODEL}\nAndroid ${Build.VERSION.RELEASE} • SDK ${Build.VERSION.SDK_INT}\nBuild: ${Build.DISPLAY}", 14, Color.WHITE)
        card("🌐  Internet & Network", "Wi-Fi, mobile data, DNS और connection जाँचें") { networkPage() }
        card("🧰  Android Troubleshooting", "Bootloop, recovery, update और सामान्य त्रुटियाँ") { troubleshootPage() }
        card("🔓  Bootloader & Root", "आधिकारिक unlock, ADB/Fastboot और Magisk की जानकारी") { rootPage() }
        card("🛡  Play Integrity", "Device certification और वैध सुधार के उपाय") { integrityPage() }
        card("📷  Screenshot से सहायता", "त्रुटि का चित्र चुनें और सही निर्देश पाने के लिए विवरण जोड़ें") { screenshotPage() }
        card("📱  Device Compatibility", "मॉडल, Android और root संकेत") { compatibilityPage() }
        card("🧠  समस्या-समाधान डेटाबेस", "लक्षण और error code से उपाय खोजें") { databasePage() }
        card("⚙️  Safe Script Runner", "सीमित read-only निदान कमांड") { scriptPage() }
        card("📦  सुरक्षित File Distribution", "GitHub Releases से APK") { distributionPage() }
        card("🛡  Security & Verification", "सुरक्षा जाँच और सुरक्षित प्रक्रिया") { securityPage() }
        card("📱  Device Information", "फ़ोन और Android का तकनीकी विवरण") { devicePage() }
        button(root, "अपडेट जाँचें") { checkUpdate(true) }
        button(root, "About / Developer") { aboutPage() }
        text(root, "शैक्षिक उपयोग के लिए। किसी भी firmware या command को चलाने से पहले अपने model और build का मिलान करें.", 12, 0xFF87949E.toInt())
    }

    private fun networkPage() {
        base("Internet & Network", "पहले जाँचें, फिर सुरक्षित सुधार अपनाएँ")
        button(root, "अभी Network जाँचें") { runNetworkCheck() }
        button(root, "Wi-Fi Settings खोलें") { startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
        button(root, "Mobile Network Settings खोलें") { startActivity(Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS)) }
        button(root, "Private DNS Settings खोलें") { startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
        text(root, "सामान्य जाँच क्रम", 18, gold, true)
        text(root, "1. Airplane mode बंद करें।\n2. Wi-Fi या mobile data को बंद करके फिर चालू करें।\n3. फोन और router restart करें।\n4. SIM में data plan और signal जाँचें।\n5. APN को operator के आधिकारिक मान पर reset करें।\n6. VPN / Private DNS को अस्थायी रूप से जाँचें।\n7. अंतिम उपाय के रूप में Network settings reset करें; इससे saved Wi-Fi और Bluetooth connections हट सकते हैं.", 14, Color.WHITE)
    }

    private fun runNetworkCheck() {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val n = cm.activeNetwork
        val caps = n?.let { cm.getNetworkCapabilities(it) }
        val connected = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        val wifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val mobile = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val msg = "Network: ${if (connected) "Connected" else "Not connected"}\nInternet validated: ${if (validated) "Yes" else "No / not confirmed"}\nWi-Fi: ${if (wifi) "Active" else "Inactive"}\nMobile data transport: ${if (mobile) "Active" else "Inactive"}\n\nयह स्थानीय Android network status है; इससे website या SIM plan की पूरी जाँच नहीं होती।"
        AlertDialog.Builder(this).setTitle("Network report").setMessage(msg).setPositiveButton("ठीक", null).show()
    }

    private fun troubleshootPage() {
        base("Troubleshooting", "लक्षण चुनें")
        val topics = listOf(
            "Bootloop / Restart" to "चार्जिंग जाँचें। हाल में लगाया गया app/update कारण हो सकता है। पहले Recovery में cache विकल्प केवल तभी चुनें जब आपके model में उपलब्ध हो। Factory reset से data मिटता है—backup के बिना न करें।",
            "Recovery Mode" to "अपने निर्माता की आधिकारिक सहायता में exact model के recovery key combination देखें। Recovery में अनजान विकल्प न चुनें।",
            "System Update Failed" to "पर्याप्त storage, stable Wi-Fi, battery और सही date/time जाँचें। केवल निर्माता का आधिकारिक update package लें।",
            "Phone Slow / Heating" to "Storage खाली करें, अनावश्यक background apps बंद करें, system update जाँचें। तापमान बहुत अधिक हो तो उपयोग रोकें।",
            "App Crash" to "App update, Android update और storage जाँचें। पहले force stop / cache clear करें; Clear data से app data मिट सकता है।"
        )
        topics.forEach { (t,d) -> card(t,d) { AlertDialog.Builder(this).setTitle(t).setMessage(d).setPositiveButton("ठीक",null).show() } }
    }

    private fun rootPage() {
        base("Bootloader, ADB & Root", "केवल अपने उपकरण और निर्माता द्वारा समर्थित प्रक्रिया अपनाएँ")
        text(root, "Bootloader unlock", 19, gold, true)
        text(root, "Unlock करने से सामान्यतः सभी user data मिटते हैं और सुरक्षा कम हो सकती है। कुछ कंपनियाँ unlock की अनुमति नहीं देतीं। पहले backup लें, OEM unlocking की उपलब्धता और निर्माता की आधिकारिक शर्तें जाँचें।", 14, Color.WHITE)
        button(root, "Developer Options खोलें") { startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
        text(root, "ADB / Fastboot", 19, gold, true)
        text(root, "ADB debugging केवल भरोसेमंद computer पर चालू करें। काम पूरा होने पर USB debugging बंद करें और computer authorization revoke करें। Fastboot commands device-specific होती हैं; गलत command से device unusable हो सकता है।", 14, Color.WHITE)
        text(root, "Magisk / Root", 19, gold, true)
        text(root, "Root करने से warranty, banking apps, updates और device security प्रभावित हो सकते हैं। केवल अपने exact model/build की आधिकारिक firmware image और Magisk के वर्तमान आधिकारिक निर्देश देखें। अनजान patched boot images डाउनलोड न करें।", 14, Color.WHITE)
        button(root, "Official Magisk project खोलें") { openUrl("https://github.com/topjohnwu/Magisk") }
        button(root, "Android Platform Tools जानकारी") { openUrl("https://developer.android.com/tools/releases/platform-tools") }
    }

    private fun integrityPage() {
        base("Play Integrity", "वैध device state की जाँच और सुधार")
        text(root, "यह ऐप attestation spoofing या सुरक्षा जाँच को bypass नहीं करता।", 16, gold, true)
        text(root, "सुरक्षित जाँच:\n• Play Store → Settings → About में Play Protect certification देखें।\n• Android और Google Play system update लगाएँ।\n• यदि bootloader unlock / custom ROM है, तो निर्माता के आधिकारिक stock software और relock निर्देश पढ़ें।\n• गलत firmware flash या बिना पुष्टि bootloader relock न करें।\n• समस्या बनी रहे तो निर्माता या Google सहायता से संपर्क करें।", 14, Color.WHITE)
        button(root, "Google Play Protect सहायता") { openUrl("https://support.google.com/googleplay/answer/7165974") }
    }

    private fun screenshotPage() {
        base("Screenshot Help", "चित्र और समस्या विवरण सीधे Telegram या किसी अन्य सहायता ऐप में साझा करें")
        val label = TextView(this).apply {
            text = selectedImageLabel
            setTextColor(Color.WHITE)
            textSize = 14f
        }
        root.addView(label)
        button(root, "Screenshot / Image चुनें") {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivityForResult(i, pickImage)
        }
        val input = EditText(this).apply {
            hint = "त्रुटि कब आती है? आपने क्या किया?"
            setTextColor(Color.WHITE)
            setHintTextColor(0xFF9EADB8.toInt())
            minLines = 4
            gravity = Gravity.TOP
            setPadding(12,12,12,12)
            setBackgroundColor(panel)
        }
        root.addView(input, LinearLayout.LayoutParams(-1, 150).apply { topMargin = 12 })
        button(root, "समस्या और चित्र साझा करें") {
            val report = "Droid Fix Live सहायता अनुरोध\\nDevice: ${Build.MANUFACTURER} ${Build.MODEL}\\nAndroid: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})\\nBuild: ${Build.DISPLAY}\\nIssue: ${input.text}"
            val uri = selectedImageUri
            val send = if (uri != null) {
                Intent(Intent.ACTION_SEND).apply {
                    type = contentResolver.getType(uri) ?: "image/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, report)
                    clipData = android.content.ClipData.newUri(contentResolver, "Diagnostic screenshot", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, report)
                }
            }
            startActivity(Intent.createChooser(send, "Droid Fix Live सहायता भेजें"))
        }
        text(root, "चित्र चुने जाने पर वह साझा संदेश के साथ भेजा जाएगा। Telegram चुनकर अपने सहायता Bot को भेज सकते हैं।", 12, gold)
        text(root, "गोपनीय जानकारी, OTP, पासवर्ड या निजी दस्तावेज़ साझा न करें।", 12, 0xFF9EADB8.toInt())
    }

    @Deprecated("Deprecated in Android API; kept for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickImage && resultCode == RESULT_OK) {
            selectedImageUri = data?.data
            selectedImageLabel = if (selectedImageUri != null) "चित्र चुना गया: ${selectedImageUri!!.lastPathSegment ?: "Image"}" else "कोई चित्र नहीं चुना"
            Toast.makeText(this, if (selectedImageUri != null) "चित्र तैयार है; अब साझा करें।" else "चित्र नहीं चुना गया।", Toast.LENGTH_LONG).show()
        }
    }

    private fun rootedHint(): Boolean {
        return arrayOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su").any { java.io.File(it).exists() } ||
            (Build.TAGS?.contains("test-keys") == true)
    }

    private fun compatibilityPage() {
        base("Device Compatibility", "आपके उपकरण की पहचान")
        text(root, "Manufacturer: " + Build.MANUFACTURER + "\nBrand: " + Build.BRAND + "\nModel: " + Build.MODEL + "\nDevice: " + Build.DEVICE + "\nAndroid: " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\nBuild: " + Build.DISPLAY + "\nRoot संकेत: " + if (rootedHint()) "संभावित संकेत मिले" else "सामान्य जाँच में नहीं मिले", 14, Color.WHITE)
        text(root, "Root पहचान केवल संकेत देती है; systemless या छिपे हुए root को यह पक्का नहीं पहचान सकती। Firmware हमेशा exact model, region और build से मिलाएँ।", 13, gold)
    }

    private fun databasePage() {
        base("Repair Knowledge Base", "लक्षण या error code लिखें")
        val input = EditText(this).apply { hint = "bootloop, DNS, 404, Wi-Fi, app crash"; setTextColor(Color.WHITE); setHintTextColor(0xFF9EADB8.toInt()) }
        root.addView(input)
        val output = TextView(this).apply { setTextColor(Color.WHITE); textSize = 14f }
        root.addView(output)
        val data = listOf(
            "bootloop" to "Bootloop: चार्जिंग और हाल का update/app जाँचें। पहले backup लें। Factory reset से data मिटता है।",
            "wifi" to "Wi-Fi: router restart करें, दूसरे device पर जाँचें, Private DNS/VPN जाँचें और network भूलकर फिर जोड़ें।",
            "dns" to "DNS error: Private DNS और resolver जाँचें, router restart करें और hostname की spelling देखें।",
            "404" to "HTTP 404: URL गलत हो सकता है या पृष्ठ हटाया गया है। पता जाँचें।",
            "crash" to "App crash: app update करें, force stop/cache clear करें। Clear data से जानकारी मिट सकती है।",
            "update" to "System update failed: storage, battery, date/time और stable Wi-Fi जाँचें। केवल निर्माता का OTA लें।",
            "apn" to "Mobile data: SIM/plan जाँचें और operator के आधिकारिक APN की पुष्टि करें।"
        )
        button(root, "समाधान खोजें") {
            val q = input.text.toString().lowercase(Locale.ROOT).trim()
            val hits = data.filter { q.contains(it.first) || it.first.contains(q) && q.isNotBlank() }
            output.text = if (q.isBlank()) "लक्षण लिखें।" else if (hits.isEmpty()) "स्थानीय डेटाबेस में परिणाम नहीं मिला। पूरा error code और model नोट करें तथा निर्माता सहायता लें।" else hits.joinToString("\n\n") { it.second }
        }
    }

    private fun scriptPage() {
        base("Safe Script Runner", "केवल read-only निदान; कोई बदलाव या flashing नहीं")
        text(root, "Android ऐप अपने आप ADB/Fastboot host command नहीं चला सकता। यहाँ केवल सीमित स्थानीय जानकारी पढ़ी जाती है।", 13, gold)
        val cmds = linkedMapOf("System properties" to "getprop", "Storage" to "df -h", "Battery" to "dumpsys battery", "Network interfaces" to "ip addr")
        cmds.forEach { (title, command) ->
            button(root, title) {
                val result = try {
                    val p = Runtime.getRuntime().exec(arrayOf("/system/bin/sh", "-c", command))
                    val value = p.inputStream.bufferedReader().use { it.readText() }
                    p.waitFor()
                    value.take(5000).ifBlank { "कोई जानकारी नहीं मिली।" }
                } catch (e: Exception) { "यह जाँच उपलब्ध नहीं: " + e.message }
                AlertDialog.Builder(this).setTitle(title).setMessage(result).setPositiveButton("ठीक", null).show()
            }
        }
    }

    private fun distributionPage() {
        base("Secure File Distribution", "केवल परियोजना के GitHub Releases")
        text(root, "APK केवल इस परियोजना के HTTPS GitHub Release से लें। अनजान mirror या संदेश से मिली APK न लगाएँ।", 14, Color.WHITE)
        button(root, "नया संस्करण जाँचें / डाउनलोड करें") { checkUpdate(true) }
        button(root, "GitHub Releases खोलें") { openUrl("https://github.com/tarunElevation/DroidFixLive/releases") }
    }

    private fun securityPage() {
        base("Security & Verification", "सुरक्षित सुधार के नियम")
        text(root, "• Release metadata HTTPS से प्राप्त होता है।\n• Firmware exact model, region और build से मिलना चाहिए।\n• Unlock, root, reset या flash स्वतः नहीं किया जाता।\n• APK install के लिए Android की user approval आवश्यक है।\n• Play Integrity spoof या bypass नहीं किया जाता।\n• निर्माता के checksum उपलब्ध हों तो डाउनलोड की गई फ़ाइल से मिलाएँ।", 14, Color.WHITE)
        button(root, "Android सुरक्षा सहायता") { openUrl("https://support.google.com/android/answer/2812853") }
    }

    private fun devicePage() {
        base("Device Information", "यह जानकारी troubleshooting में उपयोगी है")
        text(root, "Manufacturer: ${Build.MANUFACTURER}\nBrand: ${Build.BRAND}\nModel: ${Build.MODEL}\nDevice: ${Build.DEVICE}\nProduct: ${Build.PRODUCT}\nAndroid: ${Build.VERSION.RELEASE}\nSDK: ${Build.VERSION.SDK_INT}\nBuild ID: ${Build.ID}\nFingerprint: ${Build.FINGERPRINT}\nSecurity patch: ${Build.VERSION.SECURITY_PATCH}\nApp version: 1.0", 13, Color.WHITE)
        button(root, "जानकारी Share करें") {
            val details = "${Build.MANUFACTURER} ${Build.MODEL}\nAndroid ${Build.VERSION.RELEASE}\nBuild ${Build.DISPLAY}\nFingerprint ${Build.FINGERPRINT}"
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type="text/plain"; putExtra(Intent.EXTRA_TEXT,details) },"Share device info"))
        }
    }

    private fun aboutPage() {
        base("About Droid Fix Live", "Android troubleshooting companion")
        text(root, "Created by Tarun Chauhan", 19, gold, true)
        text(root, "YouTube: @TarunChauhan-q5k\n\nयह ऐप शैक्षिक और समस्या-निवारण सहायता के लिए है। यह निर्माता या Google का आधिकारिक ऐप नहीं है। Bootloader unlock, root, firmware flash और reset से data loss या device damage हो सकता है। हर निर्देश को अपने exact model/build के लिए सत्यापित करें।", 14, Color.WHITE)
        button(root, "YouTube Channel खोलें") { openUrl("https://www.youtube.com/@TarunChauhan-q5k") }
        button(root, "GitHub Repository खोलें") { openUrl("https://github.com/tarunElevation/DroidFixLive") }
    }

    private fun checkUpdate(showNoUpdate: Boolean) {
        Thread {
            try {
                val c = URL("https://api.github.com/repos/tarunElevation/DroidFixLive/releases/latest").openConnection() as HttpURLConnection
                c.setRequestProperty("Accept","application/vnd.github+json")
                c.connectTimeout = 8000; c.readTimeout = 8000
                val obj = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
                val tag = obj.optString("tag_name")
                val assets = obj.optJSONArray("assets")
                var apk: String? = null
                if (assets != null) for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    if (a.optString("name").endsWith(".apk", true)) { apk = a.optString("browser_download_url"); break }
                }
                runOnUiThread {
                    if (apk != null && tag.isNotBlank() && tag.removePrefix("v") != packageManager.getPackageInfo(packageName, 0).versionName) {
                        AlertDialog.Builder(this).setTitle("Droid Fix Live update")
                            .setMessage("नया संस्करण $tag उपलब्ध है। क्या आप APK डाउनलोड करना चाहते हैं?")
                            .setPositiveButton("Download") { _,_ -> downloadApk(apk!!, tag) }
                            .setNegativeButton("बाद में",null).show()
                    } else if (showNoUpdate) Toast.makeText(this,"अभी कोई नया संस्करण उपलब्ध नहीं है।",Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                if (showNoUpdate) runOnUiThread { Toast.makeText(this,"Update जाँच नहीं हो सकी। Internet जाँचें।",Toast.LENGTH_SHORT).show() }
            }
        }.start()
    }

    private fun downloadApk(url: String, tag: String) {
        if (!url.startsWith("https://github.com/")) {
            Toast.makeText(this, "सुरक्षा कारण से यह डाउनलोड स्रोत स्वीकार नहीं है।", Toast.LENGTH_LONG).show()
            return
        }
        try {
            val req = DownloadManager.Request(Uri.parse(url))
                .setTitle("Droid Fix Live " + tag)
                .setDescription("GitHub Release APK डाउनलोड हो रहा है")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "DroidFixLive-" + tag + ".apk")
                .setAllowedOverMetered(true).setAllowedOverRoaming(false)
            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            val id = manager.enqueue(req)
            val dialog = ProgressDialog(this).apply {
                setTitle("APK डाउनलोड हो रहा है")
                setProgressStyle(ProgressDialog.STYLE_HORIZONTAL)
                max = 100
                setCancelable(false)
                show()
            }
            val poll = object : Runnable {
                override fun run() {
                    val cursor = manager.query(DownloadManager.Query().setFilterById(id))
                    if (cursor == null || !cursor.moveToFirst()) {
                        cursor?.close(); dialog.dismiss()
                        Toast.makeText(this@MainActivity, "डाउनलोड स्थिति नहीं मिली।", Toast.LENGTH_LONG).show()
                        return
                    }
                    val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                    val soFar = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                    val total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                    val local = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI))
                    cursor.close()
                    if (total > 0) dialog.progress = ((soFar * 100L) / total).toInt().coerceIn(0, 100)
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        dialog.dismiss()
                        if (!local.isNullOrBlank()) {
                            AlertDialog.Builder(this@MainActivity).setTitle("डाउनलोड पूरा हुआ")
                                .setMessage("Android Package Installer से स्थापना की अनुमति दें।")
                                .setPositiveButton("Install") { _, _ -> requestInstall(Uri.parse(local)) }
                                .setNegativeButton("बाद में", null).show()
                        }
                    } else if (status == DownloadManager.STATUS_FAILED) {
                        dialog.dismiss()
                        Toast.makeText(this@MainActivity, "डाउनलोड विफल हुआ।", Toast.LENGTH_LONG).show()
                    } else handler.postDelayed(this, 500)
                }
            }
            handler.post(poll)
        } catch (_: Exception) {
            Toast.makeText(this, "डाउनलोड शुरू नहीं हो सका।", Toast.LENGTH_LONG).show()
        }
    }

    private fun requestInstall(uri: Uri) {
        try {
            if (Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
                startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + packageName)))
                Toast.makeText(this, "स्थापना अनुमति दें, फिर Downloads से APK खोलें।", Toast.LENGTH_LONG).show()
                return
            }
            startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (_: Exception) {
            Toast.makeText(this, "Downloads से APK खोलें।", Toast.LENGTH_LONG).show()
        }
    }

    private fun openUrl(url: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: Exception) { Toast.makeText(this,"Link नहीं खुला।",Toast.LENGTH_SHORT).show() }
    }
}
