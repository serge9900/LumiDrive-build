"""Restore a distinct two-column tile view without changing item actions or playback."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

root = Path(sys.argv[1]).resolve()
base = root / 'fermata/src/main'
a = '{http://schemas.android.com/apk/res/android}'
c = '{http://schemas.android.com/apk/res-auto}'
ET.register_namespace('android', a[1:-1])
ET.register_namespace('app', c[1:-1])

path = base / 'java/me/aap/fermata/ui/view/MediaItemListView.java'
source = path.read_text(encoding='utf-8')
old = 'int span = (int) Math.max(cfg.screenWidthDp / (220 * scale), 1);'
assert source.count(old) == 1, 'Unexpected grid column calculation'
source = source.replace(old, 'int span = (int) Math.max(cfg.screenWidthDp / (180 * scale), 2);')
path.write_text(source, encoding='utf-8')

path = base / 'res/layout/media_item_grid_layout.xml'
tree = ET.parse(path)
nodes = list(tree.getroot())
expected = ['media_item_icon', 'media_item_title', 'media_item_subtitle',
            'media_stream_progress', 'media_item_checkbox', 'lumi_item_actions']
assert [n.get(a + 'id').split('/')[-1] for n in nodes] == expected

def constraints(node, **values):
    for key in list(node.attrib):
        if key.startswith(c + 'layout_constraint'):
            del node.attrib[key]
    for key, value in values.items():
        node.set(c + 'layout_constraint' + key, value)

icon, title, subtitle, progress, checkbox, actions = nodes
constraints(icon, Start_toStartOf='parent', Top_toTopOf='parent')
icon.set(a + 'layout_marginTop', '12dp')
constraints(title, Start_toStartOf='parent', End_toEndOf='parent',
            Top_toBottomOf='@id/media_item_icon')
constraints(subtitle, Start_toStartOf='parent', End_toEndOf='parent',
            Top_toBottomOf='@id/media_item_title', Bottom_toBottomOf='parent')
for node in (title, subtitle):
    node.set(a + 'layout_marginStart', '12dp')
    node.set(a + 'layout_marginEnd', '12dp')
    node.set(a + 'singleLine', 'false')
    node.set(a + 'maxLines', '2')
    node.set(a + 'ellipsize', 'end')
subtitle.set(a + 'layout_marginBottom', '12dp')
for node in (checkbox, actions):
    constraints(node, End_toEndOf='parent', Top_toTopOf='parent')

ET.indent(tree, space='    ')
tree.write(path, encoding='unicode')
assert path.read_text() != (base / 'res/layout/media_item_list_layout.xml').read_text()
assert len(nodes) == 6  # MediaItemView accesses the first five children by index.
print('Grid tiles restored: at least two columns, titles below icons, existing actions retained.')
