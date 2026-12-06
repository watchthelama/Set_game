package de.setspiel;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.os.Vibrator;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

public class MainActivity extends Activity {
 WebView web; AudioTrack chord;
 @Override public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true); web.getSettings().setSupportZoom(false); web.getSettings().setBuiltInZoomControls(false); web.getSettings().setDisplayZoomControls(false); web.addJavascriptInterface(this,"Native"); setContentView(web); web.loadUrl("file:///android_asset/index.html");}
 private void playChord(){try{
 if(chord==null){int rate=22050; short[] pcm=new short[(int)(rate*.65)]; double[] notes={261.626,329.628,391.995};
 for(int i=0;i<pcm.length;i++){double t=(double)i/rate,sum=0;for(int n=0;n<notes.length;n++){double x=t-n*.035;if(x<0)continue;double env=Math.min(1,x/.008)*Math.exp(-7*x);double f=notes[n];sum+=env*(Math.sin(2*Math.PI*f*x)+.38*Math.sin(4*Math.PI*f*x)+.16*Math.sin(6*Math.PI*f*x));}pcm[i]=(short)(sum*6000*Math.min(1,(pcm.length-i)/500.0));}
 chord=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(pcm.length*2).build();chord.write(pcm,0,pcm.length);}
 if(chord.getPlayState()==AudioTrack.PLAYSTATE_PLAYING)chord.stop();chord.reloadStaticData();chord.play();}catch(Exception e){}}
 @JavascriptInterface public void feedback(boolean sound,boolean vibration,boolean good){runOnUiThread(()->{if(vibration){Vibrator v=(Vibrator)getSystemService(Context.VIBRATOR_SERVICE);if(v!=null)v.vibrate(good?45:130);}if(sound&&good)playChord();});}
 @Override protected void onPause(){super.onPause();web.evaluateJavascript("pauseGame()",null);}
 @Override protected void onDestroy(){if(chord!=null){chord.release();chord=null;}super.onDestroy();}
 @Override public void onBackPressed(){web.evaluateJavascript("menu()",null);}
}
