package me.aap.fermata.addon.tv;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONObject;

public class LumiVPortalApiTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        for (String invalid : new String[]{"https://example.com/list.m3u", "portal::[key:]http://example.com/",
                "portal::[key:secret]file:///tmp/x", "portal::[key:secret]http://user:pass@example.com/",
                "portal::[key:secret]http://example.com/#secret"}) {
            try { new LumiVPortalApi(invalid); throw new AssertionError(); }
            catch (IOException expected) { check(!expected.toString().contains("secret")); }
        }
        check(LumiVPortalApi.streamUrl("https://example.com/video.m3u8?token=fixture"));
        check(!LumiVPortalApi.streamUrl("javascript:alert(1)"));
        JSONObject first = new JSONObject("{\"cmd\":\"list\",\"fid\":12,\"offset\":0,\"limit\":30}");
        JSONObject next = LumiVPortalApi.nextRequest(first, new JSONObject("{\"type\":\"next\"}"), 30);
        check(next.getInt("offset") == 30 && next.getInt("fid") == 12 && first.getInt("offset") == 0);
        JSONObject cursor = LumiVPortalApi.nextRequest(first,
                new JSONObject("{\"request\":{\"offset\":60,\"cursor\":\"fixture\"}}"), 30);
        check(cursor.getInt("offset") == 60 && cursor.getString("cursor").equals("fixture"));
        AtomicInteger mode = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/", exchange -> {
            JSONObject request = new JSONObject(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            check(request.getString("key").equals("fixture-secret") && request.getString("app").equals("LumiDrive"));
            check(exchange.getRequestMethod().equals("POST"));
            String body = mode.get() == 0 ? "{\"type\":\"category\",\"items\":[]}" : "{\"type\":\"error\",\"message\":\"fixture-secret\"}";
            byte[] data = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, data.length);
            exchange.getResponseBody().write(data); exchange.close();
        });
        server.start();
        try {
            LumiVPortalApi api = new LumiVPortalApi("portal::[key:fixture-secret]http://127.0.0.1:" + server.getAddress().getPort() + "/api/");
            check(api.request(first).getJSONArray("items").length() == 0);
            check(!first.has("key") && !first.has("app"));
            mode.set(1);
            try { api.request(first); throw new AssertionError(); }
            catch (IOException e) { check(!e.toString().contains("fixture-secret") && e.getCause() == null); }
        } finally { server.stop(0); }
        System.out.println("VPortal parsing, pagination, HTTP requests and redacted errors passed.");
    }
}
