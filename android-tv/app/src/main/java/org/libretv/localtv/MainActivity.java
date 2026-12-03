package org.libretv.localtv;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.widget.*;
import android.view.*;
import java.io.*;
import java.net.*;
import java.util.UUID;
import java.util.zip.*;
import java.util.concurrent.atomic.AtomicBoolean;
public class MainActivity extends Activity {
 static final AtomicBoolean started=new AtomicBoolean();
 static volatile String failure=null;
 static final String URL="http://127.0.0.1:18080";
 static native int startNode(String root,String password);
 WebView web; TextView status;
 @Override public void onCreate(Bundle b){
 super.onCreate(b);
 status=new TextView(this);status.setText("正在启动 LibreTV…");status.setTextSize(24);setContentView(status);
 String password=getPreferences(0).getString("password",null);
 if(password==null){password=UUID.randomUUID().toString().substring(0,12);getPreferences(0).edit().putString("password",password).apply();}
 final String pass=password;
 if(started.compareAndSet(false,true)) new Thread(()->{try{
 File root=new File(getFilesDir(),"server");root.mkdirs();
 try(ZipInputStream z=new ZipInputStream(getAssets().open("server.zip"))){
 ZipEntry e;byte[] buf=new byte[65536];while((e=z.getNextEntry())!=null){
 File f=new File(root,e.getName());if(!f.getCanonicalPath().startsWith(root.getCanonicalPath()+File.separator))throw new IOException("invalid archive path");
 if(e.isDirectory()){f.mkdirs();continue;}f.getParentFile().mkdirs();
 try(FileOutputStream o=new FileOutputStream(f)){int n;while((n=z.read(buf))>0)o.write(buf,0,n);}
 }}
 System.loadLibrary("node");System.loadLibrary("bridge");int code=startNode(root.getAbsolutePath(),pass);failure="Node exited: "+code;
 }catch(Throwable t){failure=t.toString();}}).start();
 new Thread(()->{for(int i=0;i<180;i++){if(failure!=null){runOnUiThread(()->status.setText(failure));return;}try{
 HttpURLConnection c=(HttpURLConnection)new java.net.URL(URL+"/api/status").openConnection();c.setConnectTimeout(1000);c.setReadTimeout(1000);int code=c.getResponseCode();c.disconnect();if(code<500){runOnUiThread(()->showWeb(pass));return;}
 }catch(Exception ignored){}try{Thread.sleep(1000);}catch(InterruptedException ignored){return;}}
 runOnUiThread(()->status.setText("本地服务启动超时"));}).start();
 }
 void showWeb(String password){
 LinearLayout l=new LinearLayout(this);l.setOrientation(1);
 TextView p=new TextView(this);p.setText("本机登录密码："+password+"（首次登录使用）");l.addView(p);
 web=new WebView(this);l.addView(web,new LinearLayout.LayoutParams(-1,0,1));setContentView(l);
 web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setMediaPlaybackRequiresUserGesture(false);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !r.getUrl().toString().startsWith(URL+"/");}});
 web.setFocusable(true);web.requestFocus();web.loadUrl(URL+"/");
 }
 @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
}
