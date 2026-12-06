package de.setspiel;
import android.app.Activity; import android.os.Bundle; import android.webkit.WebView; import android.webkit.JavascriptInterface; import android.os.Vibrator; import android.content.Context; import android.media.ToneGenerator; import android.media.AudioManager;
public class MainActivity extends Activity {
 WebView web; ToneGenerator tone;
 @Override public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true); web.addJavascriptInterface(this,"Native"); setContentView(web); web.loadUrl("file:///android_asset/index.html");}
 @JavascriptInterface public void feedback(boolean sound,boolean vibration,boolean good){if(vibration){Vibrator v=(Vibrator)getSystemService(Context.VIBRATOR_SERVICE); if(v!=null)v.vibrate(good?45:130);} if(sound){try{if(tone==null)tone=new ToneGenerator(AudioManager.STREAM_MUSIC,65);tone.startTone(good?ToneGenerator.TONE_PROP_ACK:ToneGenerator.TONE_PROP_NACK,120);}catch(Exception e){}}}
 @Override protected void onPause(){super.onPause();web.evaluateJavascript("pauseGame()",null);}
 @Override public void onBackPressed(){web.evaluateJavascript("menu()",null);}
}
