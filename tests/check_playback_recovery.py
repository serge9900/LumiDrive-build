"""Run after apply_lumidrive.py. Exercise the patched methods with isolated doubles."""
from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess, sys
root = Path(sys.argv[1])
web = (root/'modules/web/src/main/java/me/aap/fermata/addon/web/FermataWebClient.java').read_text()
probe = web.split('view.evaluateJavascript("',1)[1].split('", null);',1)[0]
subprocess.run(['node','-e', """
for (const mode of ['paused','progress','offline','newVideo','newPage','hidden','ready','ended','live','stuck']) {
 let timer, location={href:'watch'},navigator={onLine:true};
 let video={currentTime:10,currentSrc:'1',readyState:2,seekable:{length:1,start:()=>0,end:()=>20}};
 let document={querySelector:()=>video};
 function setTimeout(fn,ms){ if(ms!==5000) throw Error('delay');timer=fn; }
 """+probe+"""
 if(mode==='paused')video.paused=true;
 if(mode==='progress')video.currentTime++;
 if(mode==='offline')navigator.onLine=false;
 if(mode==='newVideo')video.currentSrc='2';
 if(mode==='newPage')location.href='home';
 if(mode==='hidden')document.hidden=true;
 if(mode==='ready')video.readyState=4;
 if(mode==='ended')video.ended=true;
 if(mode==='live')video.seekable.length=0;
 const before=video.currentTime;
 timer();
 if(video.currentTime!==before+(mode==='stuck'?0.05:0))throw Error(mode);
}
"""],check=True)
cb=(root/'fermata/src/main/java/me/aap/fermata/media/service/MediaSessionCallback.java').read_text()
car=(root/'fermata/src/auto/java/me/aap/fermata/auto/CarService.java').read_text()
def method(src, signature):
    start=src.index(signature)
    depth=0
    for pos in range(src.index('{',start),len(src)):
        depth+=(src[pos]=='{')-(src[pos]=='}')
        if depth==0:return src[start:pos+1]
    raise AssertionError(signature)

java = """
class Check {
 static class Log { static void i(Object... x){} static void w(Object... x){} }
 static class BuildConfig { static boolean AUTO=true; }
 static class FermataApplication {
  static FermataApplication get(){return new FermataApplication();}
  boolean isConnectedToAuto(){return true;}
 }
 static class Task {void cancel(){}}
 int plays;
 Task playerTask=new Task();
 Task play(){plays++;return playerTask;}
 boolean isPlaying(){return false;}
 void onPause(){}
 boolean blockAutomaticCarResume, carPlaybackExplicitlyStarted;
 """ + '\n'.join(method(cb,'public void '+n+'()') for n in
 ['beginCarSessionWithoutAutoplay','preventUnrequestedCarResume','allowExplicitCarPlayback','endCarSession','onPlay']) + """
 static class Base {int destroyed; public void onCreate(){} public void onDestroy(){destroyed++;}}
 static class MediaSessionCallback extends Check {}
 static class FermataMediaServiceConnection {
  boolean disconnected;
  MediaSessionCallback getMediaSessionCallback(){return new MediaSessionCallback();}
  void disconnect(){disconnected=true;}
 }
 static class MainCarActivity {static FermataMediaServiceConnection service;}
 static class Car extends Base {
 """+car.split('extends CarActivityService {')[1].split('@Override')[0]+method(car,'public void onCreate()')+method(car,'public void onDestroy()')+"""
 }
 static class PlayableItem {boolean isVideo(){return false;}}
 static class StreamItem extends PlayableItem {}
 static class MediaEngine {
  int prepares;
  boolean broken;
  PlayableItem item=new StreamItem();
  PlayableItem getSource(){return item;}
  void prepare(PlayableItem i){prepares++;if(broken)throw new IllegalStateException();}
  void setVideoView(Object v){}
 }
 boolean tryAnotherEngine=true;
 MediaEngine engine=new MediaEngine(), pendingFallback, vlc=new MediaEngine();
 int switches,stops;
 Object videoView;
 Object getVideoView(){return null;}
 Check getEngineManager(){return this;}
 MediaEngine createAnotherEngine(MediaEngine old,Check listener){switches++;return vlc;}
 """+method(cb,'private static String lumiPlaybackTag')+"""
 void fail(MediaEngine engine){
  Throwable ex=new RuntimeException();
  """+method(cb,'public void onEngineError').split('Throwable ex) {')[1].split('String msg;')[0]+"""
  PlayableItem i=engine.getSource();
  Log.w(lumiPlaybackTag(i), "engine error;"""+method(cb,'public void onEngineError').split('Log.w(lumiPlaybackTag(i), "engine error;')[1].split('PlaybackStateCompat state')[0]+"""
  stops++;
 }
 public static void main(String[] args){
  Check player=new Check();
  MediaEngine mp=player.engine;
  player.fail(mp);
  assert player.pendingFallback==player.vlc && player.vlc.prepares==1 && player.stops==0;
  player.fail(mp);assert player.switches==1 && player.stops==0;
  player.fail(player.vlc);assert player.stops==1 && player.switches==1;
  Check bad=new Check();bad.vlc.broken=true;bad.fail(bad.engine);
  assert bad.stops==1 && bad.pendingFallback==null;
  assert lumiPlaybackTag(new StreamItem()).contains("[IPTV]");
  Check c=new Check();
  c.beginCarSessionWithoutAutoplay();c.onPlay();assert c.plays==0;
  c.allowExplicitCarPlayback();c.preventUnrequestedCarResume();c.onPlay();assert c.plays==1;
  c.endCarSession();c.beginCarSessionWithoutAutoplay();c.onPlay();assert c.plays==1;
  Car empty=new Car();empty.onCreate();empty.onDestroy();assert empty.destroyed==1;
  Car old=new Car(), active=new Car();old.onCreate();active.onCreate();
  var link=MainCarActivity.service=new FermataMediaServiceConnection();
  old.onDestroy();assert old.destroyed==1 && !link.disconnected && MainCarActivity.service==link;
  active.onDestroy();assert active.destroyed==1 && link.disconnected && MainCarActivity.service==null;
 }
}
"""
with TemporaryDirectory() as tmp:
    path=Path(tmp)/'Check.java'
    path.write_text(java.replace('android.os.SystemClock.elapsedRealtime()', 'System.currentTimeMillis()'))
    subprocess.run(['java','-ea',str(path)],check=True)
print('Fallback, IPTV, YouTube stall, Auto lifecycle and explicit playback checks passed')
