package me.aap.fermata.addon.tv;

public class LumiVPortalProfilesTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        String oldLink = "portal::[key:old-fixture]http://example.com/api/";
        LumiVPortalProfiles values = new LumiVPortalProfiles("[]", oldLink);
        check(values.list().size() == 1);
        String first = values.list().get(0).id;
        check(!first.contains("fixture") && values.get(first).link.equals(oldLink));
        values = new LumiVPortalProfiles(values.serialize(), oldLink);
        check(values.list().size() == 1 && values.list().get(0).id.equals(first));
        String second = values.put(null, "Семейная видеотека", "portal::[key:second]https://example.org/api/").id;
        check(!first.equals(second) && values.list().size() == 2);
        String updated = "portal::[key:updated]https://example.net/api/";
        values.put(second, "Дача", updated);
        values = new LumiVPortalProfiles(values.serialize(), "");
        check(values.get(first).link.equals(oldLink));
        check(values.get(second).name.equals("Дача") && values.get(second).link.equals(updated));
        values.remove(first);
        values = new LumiVPortalProfiles(values.serialize(), "");
        check(values.get(first) == null && values.get(second) != null && values.list().size() == 1);
        values.remove(first); // Removing a stale selection does not remove a different profile.
        check(values.list().size() == 1);
        values.remove(second);
        check(new LumiVPortalProfiles(values.serialize(), "").list().isEmpty());
        System.out.println("VPortal migration, multiple profiles, isolated edits and persistent deletion passed.");
    }
}
