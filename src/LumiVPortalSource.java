package me.aap.fermata.addon.tv;

import java.util.*;
import me.aap.fermata.media.lib.BrowsableItemBase;
import me.aap.fermata.media.lib.MediaLib.Item;
import me.aap.utils.async.FutureSupplier;
import static me.aap.utils.async.Completed.completed;

/** A saved source in the ordinary TV source list. The catalog opens on selection. */
public final class LumiVPortalSource extends BrowsableItemBase implements TvItem {
    public static final String SCHEME = "vportal";
    public final String profileId;
    LumiVPortalSource(TvRootItem root, String id) {
        super(SCHEME + ":" + id, root, null); profileId = id;
    }
    @Override public boolean isCacheable() { return false; }
    @Override public String getName() {
        LumiVPortalProfiles.Profile p = LumiVPortalStore.read(getLib().getContext()).get(profileId);
        return p == null ? "VPortal" : p.name;
    }
    @Override protected FutureSupplier<String> buildTitle() { return completed(getName()); }
    @Override protected FutureSupplier<String> buildSubtitle() { return completed("VPortal"); }
    @Override public int getIcon() { return me.aap.fermata.R.drawable.video; }
    @Override protected FutureSupplier<List<Item>> listChildren() { return completed(Collections.emptyList()); }
}
