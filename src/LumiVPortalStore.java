package me.aap.fermata.addon.tv;

import android.content.Context;
import android.content.SharedPreferences;

final class LumiVPortalStore {
    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("lumidrive_vportal", Context.MODE_PRIVATE);
    }
    static synchronized LumiVPortalProfiles read(Context context) {
        SharedPreferences prefs = prefs(context);
        try {
            String legacy = prefs.getString("link", "");
            LumiVPortalProfiles values = new LumiVPortalProfiles(prefs.getString("profiles", "[]"), legacy);
            if (!legacy.isEmpty()) write(context, values);
            return values;
        } catch (Exception e) {
            // Keep the stored value intact and do not include account data in the exception.
            throw new IllegalStateException("Could not read VPortal profiles");
        }
    }
    private static void write(Context context, LumiVPortalProfiles values) throws Exception {
        prefs(context).edit().putString("profiles", values.serialize()).remove("link").apply();
    }
    static synchronized LumiVPortalProfiles.Profile save(Context context, String id, String name, String link) {
        LumiVPortalProfiles values = read(context);
        LumiVPortalProfiles.Profile profile = values.put(id, name, link);
        try { write(context, values); }
        catch (Exception e) { throw new IllegalStateException("Could not save VPortal profile"); }
        return profile;
    }
    static synchronized void remove(Context context, String id) {
        LumiVPortalProfiles values = read(context); values.remove(id);
        try { write(context, values); }
        catch (Exception e) { throw new IllegalStateException("Could not remove VPortal profile"); }
    }
}
