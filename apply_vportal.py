"""Add a separate, saved VPortal browser; existing IPTV M3U sources are unchanged."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
source = Path(__file__).resolve().parent
tv = root / 'modules/tv/src/main/java/me/aap/fermata/addon/tv'
for name in ('LumiVPortal.java', 'LumiVPortalApi.java'):
    (tv / name).write_text((source / 'src' / name).read_text(encoding='utf-8'), encoding='utf-8')

def replace(path, old, new):
    text = path.read_text(encoding='utf-8')
    assert text.count(old) == 1, f'Unexpected VPortal patch anchor in {path.name}'
    path.write_text(text.replace(old, new), encoding='utf-8')

replace(tv / 'LumiWorldTv.java', 'builder.setTitle(R.string.lumi_iptv_source);', '''builder.setTitle(R.string.lumi_iptv_source);
            builder.addItem(View.generateViewId(), me.aap.fermata.R.string.lumi_vportal)
                    .setHandler(item -> { LumiVPortal.show(fragment); return true; });''')
replace(tv / 'TvFragment.java', 'super.contributeToNavBarMenu(builder);', '''super.contributeToNavBarMenu(builder);
        builder.addItem(android.view.View.generateViewId(), me.aap.fermata.R.string.lumi_vportal)
                .setHandler(item -> { LumiVPortal.show(this); return true; });''')
for directory, label in [('values', 'VPortal — movies and series'), ('values-ru', 'VPortal — фильмы и сериалы')]:
    (root / 'fermata/src/main/res' / directory / 'lumi_vportal.xml').write_text(
        '<resources><string name="lumi_vportal">' + label + '</string></resources>', encoding='utf-8')
print('Separate VPortal browser added; existing M3U and playback core unchanged.')
