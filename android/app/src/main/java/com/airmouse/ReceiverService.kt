package com.airmouse
import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import org.java_websocket.WebSocket
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.server.WebSocketServer
import org.json.JSONObject
import java.net.InetSocketAddress

class ReceiverService:Service() {
 private var server:WebSocketServer?=null
 override fun onCreate(){super.onCreate();startForeground(41,notification());startServer()}
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int)=START_STICKY
 private fun notification():Notification {
  val channel="airmouse_receiver"
  if(Build.VERSION.SDK_INT>=26)getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(channel,"AirMouse receiver",NotificationManager.IMPORTANCE_LOW))
  return NotificationCompat.Builder(this,channel).setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("AirMouse receiver active").setContentText("Waiting for tracker on Wi-Fi").setOngoing(true).build()
 }
 private fun startServer(){
  server=object:WebSocketServer(InetSocketAddress("0.0.0.0",8765)){
   override fun onOpen(conn:WebSocket,handshake:ClientHandshake){conn.send("{\"type\":\"connected\"}")}
   override fun onClose(conn:WebSocket,code:Int,reason:String,remote:Boolean){AirMouseAccessibilityService.instance?.releasePointer()}
   override fun onMessage(conn:WebSocket,message:String){try{val d=JSONObject(message);when(d.optString("type")){"pointer"->AirMouseAccessibilityService.instance?.updatePointer(d.optDouble("x",.5).toFloat(),d.optDouble("y",.5).toFloat(),d.optBoolean("pinching",false));"release"->AirMouseAccessibilityService.instance?.releasePointer()}}catch(_:Exception){}}
   override fun onError(conn:WebSocket?,ex:Exception){}
   override fun onStart(){}
  }
  server?.isReuseAddr=true;server?.start()
 }
 override fun onDestroy(){server?.stop(1000);server=null;super.onDestroy()}
 override fun onBind(intent:Intent?):IBinder?=null
}