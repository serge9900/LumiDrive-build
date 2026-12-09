package me.aap.fermata.addon.tv;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

/** Persisted identities are random IDs, never account URLs or keys. */
public final class LumiVPortalProfiles {
    public static final class Profile {
        public final String id, name, link;
        Profile(String id, String name, String link) {
            this.id = id; this.name = name; this.link = link;
        }
    }
    private final List<Profile> profiles = new ArrayList<>();
    public LumiVPortalProfiles(String serialized, String legacyLink) throws Exception {
        JSONArray values = new JSONArray(serialized);
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < values.length(); i++) {
            JSONObject value = values.getJSONObject(i);
            String id = value.getString("id");
            UUID.fromString(id);
            if (!seen.add(id)) throw new IllegalArgumentException("Duplicate portal identity");
            profiles.add(new Profile(id, value.getString("name"), value.getString("link")));
        }
        if (legacyLink != null && !legacyLink.trim().isEmpty()) {
            boolean exists = false;
            for (Profile p : profiles) if (p.link.equals(legacyLink.trim())) exists = true;
            if (!exists) put(null, "VPortal", legacyLink);
        }
    }
    public List<Profile> list() { return new ArrayList<>(profiles); }
    public Profile get(String id) {
        for (Profile p : profiles) if (p.id.equals(id)) return p;
        return null;
    }
    public Profile put(String id, String name, String link) {
        name = name.trim(); link = link.trim();
        if (name.isEmpty()) name = "VPortal";
        if (link.isEmpty()) throw new IllegalArgumentException("Empty portal link");
        if (id == null) id = UUID.randomUUID().toString();
        Profile value = new Profile(id, name, link);
        for (int i = 0; i < profiles.size(); i++) if (profiles.get(i).id.equals(id)) {
            profiles.set(i, value); return value;
        }
        profiles.add(value); return value;
    }
    public void remove(String id) { profiles.removeIf(p -> p.id.equals(id)); }
    public String serialize() throws Exception {
        JSONArray values = new JSONArray();
        for (Profile p : profiles) values.put(new JSONObject().put("id", p.id)
                .put("name", p.name).put("link", p.link));
        return values.toString();
    }
}
