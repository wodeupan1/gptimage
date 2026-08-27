package com.gintokix.gptimage
import android.content.*
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
class GalleryStore(private val c:Context){ val dir=File(c.filesDir,"gallery").apply{mkdirs()}; fun files()=dir.listFiles()?.sortedByDescending{it.lastModified()}?:emptyList()
 suspend fun download(url:String):File=withContext(Dispatchers.IO){val bytes=OkHttpClient().newCall(Request.Builder().url(url).build()).execute().use{it.body?.bytes()?:error("空图片")};File(dir,"${System.currentTimeMillis()}.png").apply{writeBytes(bytes)}}
 suspend fun saveToAlbum(f:File)=withContext(Dispatchers.IO){val values=ContentValues().apply{put(MediaStore.Images.Media.DISPLAY_NAME,f.name);put(MediaStore.Images.Media.MIME_TYPE,"image/png");if(Build.VERSION.SDK_INT>=29)put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/GptImage")};val u=c.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values)?:error("无法创建相册文件");c.contentResolver.openOutputStream(u)!!.use{it.write(f.readBytes())}}
}
