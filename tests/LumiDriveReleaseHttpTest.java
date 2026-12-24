import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import me.aap.fermata.ui.activity.LumiDriveReleaseHttp;
public class LumiDriveReleaseHttpTest {
 public static void main(String[] args) throws Exception {
  checkDnsRecovery();
  HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
  AtomicInteger retry = new AtomicInteger(), denied = new AtomicInteger(), broken = new AtomicInteger();
  server.createContext("/retry", e -> {
   int status = retry.incrementAndGet() < 3 ? 503 : 200;
   byte[] b = "[]".getBytes(StandardCharsets.UTF_8);
   e.sendResponseHeaders(status, b.length); e.getResponseBody().write(b); e.close();
  });
  server.createContext("/denied", e -> { denied.incrementAndGet(); e.sendResponseHeaders(403,-1); e.close(); });
  server.createContext("/broken", e -> { broken.incrementAndGet(); e.sendResponseHeaders(200,20); e.getResponseBody().write(91); e.close(); });
  server.createContext("/chunked", e -> { e.sendResponseHeaders(200,0); e.getResponseBody().write("[]".getBytes(StandardCharsets.UTF_8)); e.close(); });
  server.start();
  String base = "http://127.0.0.1:" + server.getAddress().getPort();
  try {
   if (!"[]".equals(LumiDriveReleaseHttp.fetch(base+"/retry")) || retry.get()!=3) throw new AssertionError("retry");
   if (!"[]".equals(LumiDriveReleaseHttp.fetch(base+"/chunked"))) throw new AssertionError("chunked");
   try { LumiDriveReleaseHttp.fetch(base+"/denied"); throw new AssertionError("403 accepted"); } catch(java.io.IOException expected) {}
   if(denied.get()!=1) throw new AssertionError("403 retried");
   try { LumiDriveReleaseHttp.fetch(base+"/broken"); throw new AssertionError("truncated accepted"); } catch(java.io.IOException expected) {}
   if(broken.get()!=3) throw new AssertionError("truncated retry count");
   System.out.println("Release HTTP regression checks passed");
  } finally { server.stop(0); }
 }
 // Simulate DNS loss without modifying the system resolver or contacting GitHub.
 private static void checkDnsRecovery() throws Exception {
  AtomicInteger attempts = new AtomicInteger();
  java.net.URL.setURLStreamHandlerFactory(protocol -> !"testdns".equals(protocol) ? null :
   new java.net.URLStreamHandler() {
    protected java.net.URLConnection openConnection(java.net.URL url) throws java.io.IOException {
     if (attempts.incrementAndGet() < 3) throw new java.net.UnknownHostException(url.getHost());
     return new java.net.HttpURLConnection(url) {
      public void connect() {}
      public void disconnect() {}
      public boolean usingProxy() { return false; }
      public int getResponseCode() { return 200; }
      public long getContentLengthLong() { return 2; }
      public java.io.InputStream getInputStream() {
       return new java.io.ByteArrayInputStream(new byte[]{91, 93});
      }
     };
    }
   });
  long started = System.nanoTime();
  String body = LumiDriveReleaseHttp.fetch("testdns://example.invalid/releases");
  if (!"[]".equals(body) || attempts.get() != 3 || System.nanoTime()-started < 15_000_000_000L)
   throw new AssertionError("DNS retry delay or recovery");
 }
}
