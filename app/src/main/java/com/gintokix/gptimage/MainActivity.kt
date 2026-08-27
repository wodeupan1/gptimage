package com.gintokix.gptimage
import android.app.*
import android.content.*
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.*
import java.io.File
class MainActivity:AppCompatActivity(){
 external fun nativeAbi():String
 companion object{init{System.loadLibrary("gptimage_native")}}
 private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main);lateinit var api:ApiClient;lateinit var store:GalleryStore;lateinit var body:LinearLayout;var models=listOf<String>();var picked:Uri?=null
 override fun onCreate(b:Bundle?){super.onCreate(b);api=ApiClient(this);store=GalleryStore(this);val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};body=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(28,28,28,12)};root.addView(ScrollView(this).apply{addView(body)},LinearLayout.LayoutParams(-1,0,1f));val nav=BottomNavigationView(this);listOf(1 to "文生图",2 to "图生图",3 to "画廊",4 to "接口").forEach{nav.menu.add(0,it.first,it.first,it.second)};nav.setOnItemSelectedListener{show(it.itemId);true};root.addView(nav);setContentView(root);nav.selectedItemId=1;refreshModels()}
 fun title(s:String)=TextView(this).apply{text=s;textSize=24f;setTextColor(Color.BLACK);setPadding(0,8,0,20)}.also(body::addView)
 fun input(hint:String,multi:Boolean=false)=EditText(this).apply{this.hint=hint;if(multi)minLines=5}.also(body::addView)
 fun button(s:String,act:()->Unit)=Button(this).apply{text=s;setOnClickListener{act()}}.also(body::addView)
 fun show(id:Int){body.removeAllViews();when(id){1->generatePage();2->editPage();3->galleryPage();else->settingsPage()}}
 fun selector()=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,models.ifEmpty{listOf("请先配置并刷新模型")})}.also(body::addView)
 fun generatePage(){title("文生图");val sp=selector();val p=input("描述想生成的图片",true);val async=CheckBox(this).apply{text="使用异步接口 /v1/generate/async"}.also(body::addView);button("生成图片"){runApi{val o=api.generate(p.text.toString(),sp.selectedItem.toString(),async.isChecked);handleResult(o,false)}}}
 fun editPage(){title("图生图 / 图片编辑");val preview=ImageView(this).apply{minimumHeight=420;setBackgroundColor(0xffeeeeee.toInt())}.also(body::addView);button("选择原图"){startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="image/*";addCategory(Intent.CATEGORY_OPENABLE)},9)};val sp=selector();val p=input("描述要修改的内容",true);button("开始编辑"){val u=picked?:return@button toast("请先选图");runApi{val tmp=File(cacheDir,"edit_input");contentResolver.openInputStream(u)!!.use{it.copyTo(tmp.outputStream())};handleResult(api.edit(tmp,p.text.toString(),sp.selectedItem.toString()),true)}};picked?.let{preview.setImageURI(it)}}
 override fun onActivityResult(r:Int,c:Int,d:Intent?){super.onActivityResult(r,c,d);if(r==9&&c==RESULT_OK){picked=d?.data;show(2)}}
 fun galleryPage(){title("历史画廊");val chosen=mutableSetOf<File>();store.files().forEach{f->val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL};val cb=CheckBox(this).apply{setOnCheckedChangeListener{_,x->if(x)chosen+=f else chosen-=f}};val iv=ImageView(this).apply{layoutParams=LinearLayout.LayoutParams(0,280,1f);scaleType=ImageView.ScaleType.CENTER_CROP};Glide.with(this).load(f).into(iv);row.addView(cb);row.addView(iv);body.addView(row)};button("批量保存到系统相册"){runApi{chosen.forEach{store.saveToAlbum(it)};toast("已保存 ${chosen.size} 张")}};button("删除所选"){chosen.forEach{it.delete()};show(3)}}
 fun settingsPage(){title("API 接口设置与测试");val sp=getSharedPreferences("api",0);val base=input("服务地址，例如 https://example.com").apply{setText(sp.getString("base",""))};val key=input("API 密钥").apply{setText(sp.getString("key",""))};button("保存并测试 /v1/models"){sp.edit().putString("base",base.text.toString()).putString("key",key.text.toString()).apply();refreshModels(true)};TextView(this).apply{text="支持：/v1/generate、/v1/generate/async、/v1/edit、任务查询、/v1/models、/v1/gallery\n当前安装包架构：${nativeAbi()}"}.also(body::addView)}
 fun refreshModels(show:Boolean=false)=runApi(false){models=api.models();if(show)toast("连接成功，发现 ${models.size} 个模型")}
 suspend fun handleResult(o:com.google.gson.JsonObject,edit:Boolean){var cur=o;var urls=api.imageUrls(cur);var id=cur.get("id")?.asString?:cur.get("task_id")?.asString;for(i in 0 until 60){if(urls.isNotEmpty()||id==null)break;delay(2000);cur=api.task(id,edit);urls=api.imageUrls(cur)};if(urls.isEmpty())toast("任务已提交，可稍后重试") else{urls.forEach{store.download(it)};toast("已生成并保存 ${urls.size} 张");show(3)}}
 fun runApi(loader:Boolean=true,block:suspend()->Unit){scope.launch{try{block()}catch(e:Exception){AlertDialog.Builder(this@MainActivity).setTitle("操作失败").setMessage(e.message).setPositiveButton("确定",null).show()}}}
 fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
 override fun onDestroy(){scope.cancel();super.onDestroy()}
}
