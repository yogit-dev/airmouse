package com.airmouse
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import kotlin.math.abs

class AirMouseAccessibilityService:AccessibilityService(){
 companion object{@Volatile var instance:AirMouseAccessibilityService?=null}
 private lateinit var wm:WindowManager
 private var cursor:TextView?=null
 private val handler=Handler(Looper.getMainLooper())
 private var w=1f;private var h=1f;private var pressed=false
 private var startX=0f;private var startY=0f;private var currentX=0f;private var currentY=0f
 override fun onServiceConnected(){
  instance=this;wm=getSystemService(WINDOW_SERVICE) as WindowManager
  w=resources.displayMetrics.widthPixels.toFloat();h=resources.displayMetrics.heightPixels.toFloat()
  val v=TextView(this).apply{text="●";textSize=28f;setTextColor(0xFF8BF0B1.toInt());setShadowLayer(8f,0f,0f,0xFF000000.toInt());setPadding(8,8,8,8)}
  cursor=v
  val p=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.START}
  wm.addView(v,p)
 }
 fun updatePointer(nx:Float,ny:Float,down:Boolean){handler.post{
  val px=nx.coerceIn(0f,1f)*w;val py=ny.coerceIn(0f,1f)*h
  (cursor?.layoutParams as? WindowManager.LayoutParams)?.let{it.x=px.toInt();it.y=py.toInt();cursor?.let{v->wm.updateViewLayout(v,it)}}
  if(down&&!pressed){pressed=true;startX=px;startY=py;currentX=px;currentY=py}
  else if(down&&pressed){currentX=px;currentY=py}
  else if(!down&&pressed){pressed=false;dispatchPointerGesture(currentX,currentY)}
 }}
 private fun dispatchPointerGesture(ex:Float,ey:Float){
  val moved=abs(ex-startX)>24||abs(ey-startY)>24
  val path=Path().apply{moveTo(startX,startY);if(moved)lineTo(ex,ey)}
  val stroke=GestureDescription.StrokeDescription(path,0,if(moved)350 else 70)
  dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(),null,null)
 }
 fun releasePointer(){handler.post{if(pressed){pressed=false;dispatchPointerGesture(currentX,currentY)}}}
 override fun onAccessibilityEvent(event:android.view.accessibility.AccessibilityEvent?){}
 override fun onInterrupt(){releasePointer()}
 override fun onDestroy(){instance=null;cursor?.let{try{wm.removeView(it)}catch(_:Exception){}};cursor=null;super.onDestroy()}
}