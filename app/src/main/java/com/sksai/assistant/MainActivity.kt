package com.sksai.assistant

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("sks_ai", MODE_PRIVATE) }
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var chatBox: LinearLayout
    private lateinit var input: EditText
    private val bg = 0xFF071321.toInt()
    private val panel = 0xFF10243A.toInt()
    private val white = 0xFFF1F7FF.toInt()
    private val muted = 0xFFA5B7CC.toInt()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun label(s: String, size: Float, color: Int) = TextView(this).apply { text=s; textSize=size; setTextColor(color) }
    private fun button(s: String, action: () -> Unit) = Button(this).apply { text=s; textSize=12f; setOnClickListener { action() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(16),dp(18),dp(16),dp(12)); setBackgroundColor(bg) }
        val header = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
        header.addView(label("SKS",20f,white).apply { setPadding(dp(12),dp(10),dp(12),dp(10)); setBackgroundColor(0xFF16B8F4.toInt()) })
        val title = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(12),0,0,0) }
        title.addView(label("SKS AI",22f,white)); title.addView(label("YOUR PERSONAL AI ASSISTANT",10f,muted))
        header.addView(title, LinearLayout.LayoutParams(0,-2,1f))
        header.addView(button("सेटिंग") { showSettings() })
        root.addView(header)
        root.addView(label("नमस्ते! मैं SKS AI हूँ। पहले सेटिंग में AI Backend URL जोड़ें।",13f,muted).apply { setPadding(0,dp(14),0,dp(10)) })
        val scroll = ScrollView(this)
        chatBox = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        scroll.addView(chatBox); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        addBubble("SKS AI","आप हिंदी या English में बात कर सकते हैं।\nयह पहला APK starter है; वीडियो और Telegram विश्लेषण backend चरण में जोड़े जाएँगे।")
        val row = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
        input = EditText(this).apply { hint="SKS AI से कुछ पूछें…"; setHintTextColor(muted); setTextColor(white); textSize=15f; maxLines=4; imeOptions=EditorInfo.IME_ACTION_SEND; setBackgroundColor(panel); setPadding(dp(12),dp(10),dp(12),dp(10)) }
        row.addView(input,LinearLayout.LayoutParams(0,-2,1f)); row.addView(button("भेजें") { sendChat() })
        root.addView(row)
        root.addView(button("YouTube लिंक जोड़ें") { videoDialog() })
        root.addView(button("Screen Control अनुमति सेटिंग") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        root.addView(button("स्क्रीन कंट्रोल: Back") { SksAccessibilityService.instance?.goBack() ?: Toast.makeText(this,"पहले Android Accessibility Settings में SKS AI चालू करें",Toast.LENGTH_LONG).show() })
        setContentView(root)
    }

    private fun addBubble(who:String, text:String) {
        val v=TextView(this).apply { this.text="$who\n$text"; textSize=14f; setTextColor(white); setPadding(dp(12),dp(10),dp(12),dp(10)); setBackgroundColor(panel) }
        val lp=LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,dp(5),0,dp(5)); chatBox.addView(v,lp)
    }

    private fun sendChat() {
        val msg=input.text.toString().trim(); if(msg.isEmpty()) return
        input.setText(""); addBubble("आप",msg)
        val endpoint=prefs.getString("backend_url","") ?: ""
        if(endpoint.isBlank()) { addBubble("SKS AI","पहले सेटिंग में AI Backend URL सेव करें। API key APK में न रखें।"); return }
        addBubble("SKS AI","जवाब प्राप्त किया जा रहा है…")
        executor.execute {
            try {
                val conn=(URL(endpoint.trimEnd('/')+"/api/chat").openConnection() as HttpURLConnection)
                conn.requestMethod="POST"; conn.connectTimeout=20000; conn.readTimeout=60000; conn.doOutput=true
                conn.setRequestProperty("Content-Type","application/json")
                val body=JSONObject().put("messages",JSONArray().put(JSONObject().put("role","user").put("content",msg))).toString()
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                val stream=if(conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val data=stream.bufferedReader().use{it.readText()}
                val json=JSONObject(data)
                val answer=if(conn.responseCode in 200..299) json.optString("answer","खाली जवाब") else json.optString("error","API त्रुटि")
                runOnUiThread { addBubble("SKS AI",answer) }; conn.disconnect()
            } catch(e:Exception) { runOnUiThread { addBubble("SKS AI","कनेक्शन त्रुटि: ${e.message}") } }
        }
    }

    private fun videoDialog() {
        val edit=EditText(this).apply { hint="YouTube URL"; setTextColor(white); setHintTextColor(muted) }
        android.app.AlertDialog.Builder(this).setTitle("YouTube वीडियो लिंक").setView(edit)
            .setPositiveButton("जोड़ें") { _,_ ->
                val link=edit.text.toString().trim()
                if(link.startsWith("https://")) addBubble("वीडियो लिंक",link + "\nइसे backend से analyze करने की सुविधा अगले चरण में जोड़ी जाएगी।")
                else Toast.makeText(this,"सही https लिंक डालें",Toast.LENGTH_SHORT).show()
            }.setNegativeButton("रद्द",null).show()
    }

    private fun showSettings() {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(8),dp(18),0) }
        val url=EditText(this).apply { hint="https://your-backend.example"; setTextColor(white); setHintTextColor(muted); setText(prefs.getString("backend_url","")) }
        box.addView(label("AI Backend URL",14f,white)); box.addView(url)
        val memory=Switch(this).apply { text="Local Memory preference"; setTextColor(white); isChecked=prefs.getBoolean("memory",true) }; box.addView(memory)
        android.app.AlertDialog.Builder(this).setTitle("SKS AI सेटिंग").setView(box)
            .setPositiveButton("सेव करें") { _,_ -> prefs.edit().putString("backend_url",url.text.toString().trim()).putBoolean("memory",memory.isChecked).apply(); Toast.makeText(this,"सेटिंग सेव हुई",Toast.LENGTH_SHORT).show() }
            .setNegativeButton("बंद करें",null).show()
    }

    override fun onDestroy() { executor.shutdown(); super.onDestroy() }
}
