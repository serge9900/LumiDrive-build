"""Integrate multiple VPortal profiles into the existing TV source list."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
source = Path(__file__).resolve().parent
tv = root / 'modules/tv/src/main/java/me/aap/fermata/addon/tv'
for name in ('LumiVPortalProfiles.java', 'LumiVPortalStore.java', 'LumiVPortalSource.java'):
    (tv / name).write_text((source / 'src' / name).read_text(encoding='utf-8'), encoding='utf-8')

def replace(path, old, new):
    text = path.read_text(encoding='utf-8')
    assert text.count(old) == 1, f'Unexpected portal source patch in {path.name}: {old[:50]}'
    path.write_text(text.replace(old, new), encoding='utf-8')

p = tv / 'TvRootItem.java'
replace(p, 'extends ItemContainer<TvM3uItem>', 'extends ItemContainer<Item>')
replace(p, 'switch (scheme) {', '''switch (scheme) {
            case LumiVPortalSource.SCHEME:
                String profileId = id.substring(LumiVPortalSource.SCHEME.length() + 1);
                return completed(LumiVPortalStore.read(getLib().getContext()).get(profileId) == null
                        ? null : new LumiVPortalSource(this, profileId));''')
replace(p, '}, idList).map(v -> children);', '''}, idList).map(v -> {
            for (LumiVPortalProfiles.Profile profile : LumiVPortalStore.read(getLib().getContext()).list())
                children.add(new LumiVPortalSource(this, profile.id));
            String order = getStringPref(Pref.s("LUMI_TV_SOURCE_ORDER", ""));
            java.util.List<String> positions = java.util.Arrays.asList(order.split("\\n"));
            children.sort(java.util.Comparator.comparingInt(item -> {
                int position = positions.indexOf(item.getId());
                return position < 0 ? Integer.MAX_VALUE : position;
            }));
            return children;
        });''')
replace(p, '''protected void saveChildren(List<TvM3uItem> children) {
		applyIntArrayPref(SOURCE_IDS, CollectionUtils.map(children,
				(i, t, a) -> a[i] = toSourceId(t.getId()), int[]::new));
	}''', '''protected void saveChildren(List<Item> children) {
        java.util.List<Integer> tvIds = new java.util.ArrayList<>();
        java.util.List<String> order = new java.util.ArrayList<>();
        for (Item child : children) {
            if (child instanceof TvM3uItem) tvIds.add(toSourceId(child.getId()));
            order.add(child.getId());
        }
        applyIntArrayPref(SOURCE_IDS, tvIds.stream().mapToInt(Integer::intValue).toArray());
        applyStringPref(Pref.s("LUMI_TV_SOURCE_ORDER", ""), String.join("\\n", order));
    }''')
replace(p, 'return id.startsWith(TvM3uTrackItem.SCHEME)',
        'return id.startsWith(LumiVPortalSource.SCHEME + ":") || id.startsWith(TvM3uTrackItem.SCHEME)')
replace(p, '''protected void itemRemoved(TvM3uItem i) {
		super.itemRemoved(i);
		TvM3uFileSystemProvider.removeSource(i.getResource());
	}''', '''protected void itemRemoved(Item i) {
        super.itemRemoved(i);
        if (i instanceof LumiVPortalSource) {
            LumiVPortalStore.remove(getLib().getContext(), ((LumiVPortalSource) i).profileId);
        } else if (i instanceof TvM3uItem) {
            TvM3uFileSystemProvider.removeSource(((TvM3uItem) i).getResource());
        }
    }''')

p = tv / 'TvFragment.java'
replace(p, 'if (!(h.getItem() instanceof TvM3uItem)) return;', '''if (h.getItem() instanceof LumiVPortalSource) {
            LumiVPortalSource source = (LumiVPortalSource) h.getItem();
            b.addItem(me.aap.fermata.R.id.edit, me.aap.fermata.R.drawable.edit, me.aap.fermata.R.string.edit)
                    .setHandler(item -> { LumiVPortal.edit(this, source); return true; });
            b.addItem(me.aap.fermata.R.id.delete, me.aap.fermata.R.drawable.delete, me.aap.fermata.R.string.delete)
                    .setHandler(item -> { LumiVPortal.remove(this, source); return true; });
            return;
        }
        if (!(h.getItem() instanceof TvM3uItem)) return;''')
replace(p, '''private class TvAdapter extends ListAdapter {''', '''private class TvAdapter extends ListAdapter {
        @Override
        public FutureSupplier<?> setParent(BrowsableItem parent, boolean userAction, boolean scroll) {
            if (parent instanceof LumiVPortalSource) {
                LumiVPortal.show(TvFragment.this, (LumiVPortalSource) parent);
                return me.aap.utils.async.Completed.completedVoid();
            }
            return super.setParent(parent, userAction, scroll);
        }
''')
print('VPortal sources share the TV list, item actions and persisted source ordering.')
