package com.minhas.budgetbee;
import android.app.Activity;import android.content.*;import android.net.Uri;import android.os.*;import android.provider.MediaStore;import android.util.Base64;import android.view.*;import android.webkit.*;import android.widget.Toast;import java.io.*;
public class MainActivity extends Activity{
 private WebView webView;private ValueCallback<Uri[]> fileCb;private static final int FILE_REQ=42;
 public class Bridge{
  @JavascriptInterface public void share(final String text){runOnUiThread(new Runnable(){public void run(){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,text);startActivity(Intent.createChooser(i,"Share"));}});}
  @JavascriptInterface public void saveFile(final String name,final String mime,final String b64){save(name,mime,b64,false);}
  @JavascriptInterface public void shareFile(final String name,final String mime,final String b64){save(name,mime,b64,true);}
 }
 private void save(final String name,final String mime,final String b64,final boolean share){
  new Thread(new Runnable(){public void run(){try{byte[] data=Base64.decode(b64,Base64.DEFAULT);Uri uri=null;
   if(Build.VERSION.SDK_INT>=29){ContentValues v=new ContentValues();v.put(MediaStore.Downloads.DISPLAY_NAME,name);v.put(MediaStore.Downloads.MIME_TYPE,mime);v.put(MediaStore.Downloads.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS);uri=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);if(uri!=null){OutputStream o=getContentResolver().openOutputStream(uri);o.write(data);o.close();}}
   if(uri==null){File f=new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),name);FileOutputStream o=new FileOutputStream(f);o.write(data);o.close();uri=Uri.fromFile(f);}
   final Uri u=uri;runOnUiThread(new Runnable(){public void run(){Toast.makeText(MainActivity.this,"Saved "+name+" to Downloads",Toast.LENGTH_LONG).show();
    if(share){Intent i=new Intent(Intent.ACTION_SEND);i.setType(mime);i.putExtra(Intent.EXTRA_STREAM,u);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);try{startActivity(Intent.createChooser(i,"Share"));}catch(Exception e){}} }});}
  catch(final Exception e){runOnUiThread(new Runnable(){public void run(){Toast.makeText(MainActivity.this,"Save failed: "+e.getMessage(),Toast.LENGTH_LONG).show();}});}}}).start();
 }
 protected void onCreate(Bundle s){super.onCreate(s);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  webView=new WebView(this);webView.setLayoutParams(new ViewGroup.LayoutParams(-1,-1));
  WebSettings st=webView.getSettings();st.setJavaScriptEnabled(true);st.setDomStorageEnabled(true);st.setUseWideViewPort(true);st.setLoadWithOverviewMode(true);st.setSupportZoom(false);st.setBuiltInZoomControls(false);st.setDisplayZoomControls(false);st.setAllowFileAccess(true);st.setAllowContentAccess(true);st.setCacheMode(WebSettings.LOAD_DEFAULT);
  webView.addJavascriptInterface(new Bridge(),"Android");webView.setWebViewClient(new WebViewClient());
  webView.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams p){if(fileCb!=null)fileCb.onReceiveValue(null);fileCb=cb;try{startActivityForResult(p.createIntent(),FILE_REQ);}catch(Exception e){fileCb=null;return false;}return true;}});
  webView.setOverScrollMode(View.OVER_SCROLL_NEVER);setContentView(webView);webView.loadUrl("file:///android_asset/index.html");}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==FILE_REQ&&fileCb!=null){fileCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res,data));fileCb=null;}}
 protected void onPause(){if(webView!=null)webView.onPause();super.onPause();}
 protected void onResume(){super.onResume();if(webView!=null)webView.onResume();}
 protected void onDestroy(){if(webView!=null){webView.destroy();webView=null;}super.onDestroy();}
}
