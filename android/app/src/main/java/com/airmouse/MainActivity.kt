package com.airmouse
import android.content.Intent
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.text.format.Formatter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
 private lateinit var info: TextView
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val pad=(20*resources.displayMetrics.density).toInt()
  val layout=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(pad,pad,pad,pad); setBackgroundColor(0xFF07110E.toInt()) }
  fun text(s:String,size:Float=16f)=TextView(this).apply { text=s; textSize=size; setTextColor(0xFFF2FFF7.toInt()); setPadding(0,12,0,12) }
  layout.addView(text("AirMouse",30f)); layout.addView(text("Wireless hand-controlled Android cursor"))
  info=text(receiverInfo()); layout.addView(info)
  layout.addView(Button(this).apply { text="Start receiver"; setOnClickListener { ContextCompat.startForegroundService(this@MainActivity,Intent(this@MainActivity,ReceiverService::class.java)); info.text=receiverInfo()+"\n\nReceiver started." } })
  layout.addView(Button(this).apply { text="Stop receiver"; setOnClickListener { stopService(Intent(this@MainActivity,ReceiverService::class.java)); info.text=receiverInfo()+"\n\nReceiver stopped." } })
  layout.addView(Button(this).apply { text="Enable AirMouse accessibility"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
  layout.addView(text("Keep both phones on the same Wi-Fi. Enable the accessibility service to show the cursor and perform clicks."))
  setContentView(layout)
 }
 private fun receiverInfo():String {
  val wm=applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
  @Suppress("DEPRECATION") val ip=Formatter.formatIpAddress(wm.connectionInfo.ipAddress)
  return "Receiver address:\nws://$ip:8765\n\nBoth phones must use the same Wi-Fi."
 }
}