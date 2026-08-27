package com.gintokix.gptimage
import android.content.Context
import com.google.gson.*
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
class ApiClient(private val ctx: Context) {
 private val http=OkHttpClient.Builder().build(); private val gson=Gson(); private val json="application/json".toMediaType()
 private fun cfg()=ctx.getSharedPreferences("api",0)
 private fun url(path:String)=cfg().getString("base","")!!.trimEnd('/')+path
 private fun req(path:String,method:String="GET",body:RequestBody?=null):Request { val b=Request.Builder().url(url(path)); cfg().getString("key","")?.takeIf{it.isNotBlank()}?.let{b.header("Authorization","Bearer $it")}; return when(method){"POST"->b.post(body?:"{}".toRequestBody(json));"DELETE"->b.delete();else->b.get()}.build() }
 suspend fun raw(path:String,method:String="GET",body:RequestBody?=null):JsonObject=withContext(Dispatchers.IO){ http.newCall(req(path,method,body)).execute().use{r-> val s=r.body?.string().orEmpty(); if(!r.isSuccessful) error("HTTP ${r.code}: $s"); gson.fromJson(s,JsonObject::class.java)?:JsonObject() } }
 suspend fun models():List<String>{ val o=raw("/v1/models"); val a=(o.getAsJsonArray("data")?:o.getAsJsonArray("models"))?:JsonArray(); return a.mapNotNull{e->if(e.isJsonPrimitive)e.asString else e.asJsonObject.get("id")?.asString} }
 suspend fun generate(prompt:String,model:String,async:Boolean):JsonObject { val o=JsonObject().apply{addProperty("prompt",prompt);addProperty("model",model)}; return raw(if(async)"/v1/generate/async" else "/v1/generate","POST",gson.toJson(o).toRequestBody(json)) }
 suspend fun edit(file:File,prompt:String,model:String):JsonObject { val mp=MultipartBody.Builder().setType(MultipartBody.FORM).addFormDataPart("prompt",prompt).addFormDataPart("model",model).addFormDataPart("image",file.name,file.asRequestBody("image/*".toMediaType())).build(); return raw("/v1/edit","POST",mp) }
 suspend fun task(id:String,edit:Boolean=false)=raw(if(edit)"/v1/edit/tasks/$id" else "/v1/tasks/$id")
 suspend fun gallery()=raw("/v1/gallery")
 fun imageUrls(o:JsonObject):List<String>{ val out=mutableListOf<String>(); fun scan(e:JsonElement){when{e.isJsonObject->e.asJsonObject.entrySet().forEach{(k,v)->if((k=="url"||k=="image_url")&&v.isJsonPrimitive)out+=v.asString else scan(v)};e.isJsonArray->e.asJsonArray.forEach(::scan)}};scan(o);return out.distinct() }
}
