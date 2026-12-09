package me.aap.fermata.addon.tv;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

/** Small, paged VPortal client. Account data and provider responses are never logged. */
public final class LumiVPortalApi {
    private static final Pattern LINK = Pattern.compile(
            "^portal::(?:\\[|%5b)key:([^\\[\\]\\s<>\"\\\\]{1,1024}?)(?:\\]|%5d)(https?://[^\\s<>\"\\\\]+)$", Pattern.CASE_INSENSITIVE);
    private final String key;
    private final URL endpoint;

    public LumiVPortalApi(String link) throws IOException {
        Matcher m = LINK.matcher(link.trim());
        if (!m.matches()) throw new IOException("Invalid VPortal link");
        key = m.group(1);
        try {
            URI uri = new URI(m.group(2));
            if (uri.getHost() == null || uri.getUserInfo() != null || uri.getFragment() != null)
                throw new Exception();
            endpoint = uri.toURL();
        } catch (Exception e) { throw new IOException("Invalid VPortal address"); }
    }

    public JSONObject request(JSONObject params) throws IOException {
        HttpURLConnection connection = null;
        try {
            JSONObject body = new JSONObject(params.toString());
            body.put("app", "LumiDrive");
            body.put("key", key);
            byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
            if (bytes.length > 131072) throw new IOException();
            connection = (HttpURLConnection) endpoint.openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(20000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream out = connection.getOutputStream()) { out.write(bytes); }
            if (connection.getResponseCode() != 200) throw new IOException();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) != -1;) {
                    if (out.size() + n > 4 * 1024 * 1024 || Thread.currentThread().isInterrupted())
                        throw new IOException();
                    out.write(buffer, 0, n);
                }
            }
            JSONObject response = new JSONObject(out.toString("UTF-8"));
            String type = response.optString("type");
            if (!Arrays.asList("videoportal", "category", "multistream", "stream").contains(type))
                throw new IOException();
            return response;
        } catch (Exception e) {
            // Do not preserve causes: provider URLs, keys and bodies can appear in messages.
            throw new IOException("VPortal request failed");
        } finally { if (connection != null) connection.disconnect(); }
    }

    public static JSONObject nextRequest(JSONObject current, JSONObject next, int count) throws Exception {
        JSONObject result = new JSONObject(current.toString());
        JSONObject supplied = next.optJSONObject("request");
        if (supplied != null) for (Iterator<String> it = supplied.keys(); it.hasNext();) {
            String k = it.next(); result.put(k, supplied.get(k));
        }
        if (supplied == null || !supplied.has("offset"))
            result.put("offset", current.optInt("offset", 0) + count);
        if (result.toString().equals(current.toString())) throw new IOException("Invalid VPortal page");
        return result;
    }

    public static boolean streamUrl(String url) {
        try {
            URI u = new URI(url);
            return ("http".equalsIgnoreCase(u.getScheme()) || "https".equalsIgnoreCase(u.getScheme()))
                    && u.getHost() != null && u.getUserInfo() == null;
        } catch (Exception e) { return false; }
    }
}
