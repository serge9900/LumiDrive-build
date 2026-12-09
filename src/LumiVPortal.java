package me.aap.fermata.addon.tv;

import android.content.*;
import android.content.res.TypedArray;
import android.net.Uri;
import android.support.v4.media.MediaMetadataCompat;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.json.*;
import me.aap.fermata.media.lib.IntentPlayable;
import me.aap.fermata.media.pref.BrowsableItemPrefs;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.utils.app.App;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.ui.menu.OverlayMenu;
import me.aap.utils.ui.view.DialogBuilder;
import me.aap.utils.ui.view.DialogView;
import static me.aap.utils.async.Completed.completed;

/** Paged VPortal browser using the same in-screen dialog path as World channels. */
public final class LumiVPortal {
    private final TvFragment fragment;
    private final MainActivityDelegate activity;
    private final Context context;
    private LumiVPortalSource source;
    private final Deque<Page> history = new ArrayDeque<>();
    private LumiVPortalApi api;
    private int foreground, background;
    private static final class Page {
        final JSONObject request; final String title;
        Page(JSONObject r, String t) { request = r; title = t; }
    }

    private LumiVPortal(TvFragment fragment) {
        this.fragment = fragment;
        activity = fragment.getMainActivity();
        context = activity.getContextMenu().getContext();
        TypedArray colors = context.obtainStyledAttributes(new int[]{android.R.attr.textColorPrimary,
                android.R.attr.colorBackground});
        foreground = colors.getColor(0, 0xfffaf7ff);
        background = colors.getColor(1, 0xff24173d);
        colors.recycle();
    }

    public static void show(TvFragment fragment) {
        if (!fragment.isAdded() || fragment.getView() == null || fragment.isHidden()) return;
        new LumiVPortal(fragment).configure();
    }
    public static void show(TvFragment fragment, LumiVPortalSource source) {
        if (!fragment.isAdded() || fragment.getView() == null || fragment.isHidden()) return;
        LumiVPortal browser = new LumiVPortal(fragment); browser.source = source; browser.open();
    }
    public static void edit(TvFragment fragment, LumiVPortalSource source) {
        LumiVPortal browser = new LumiVPortal(fragment); browser.source = source; browser.configure();
    }
    public static void remove(TvFragment fragment, LumiVPortalSource source) {
        LumiVPortal browser = new LumiVPortal(fragment); browser.source = source; browser.remove();
    }

    private String text(String ru, String en) {
        return "ru".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage()) ? ru : en;
    }
    private boolean active(View view) {
        return fragment.isAdded() && !fragment.isHidden() && view.isAttachedToWindow();
    }
    private void open() {
        LumiVPortalProfiles.Profile profile = source == null ? null
                : LumiVPortalStore.read(context).get(source.profileId);
        if (profile == null) { configure(); return; }
        try { api = new LumiVPortalApi(profile.link); load(new Page(new JSONObject(), profile.name)); }
        catch (Exception e) { configure(); }
    }

    private LinearLayout panel() {
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (12 * context.getResources().getDisplayMetrics().density);
        panel.setPadding(padding, padding, padding, padding);
        panel.setBackgroundColor(background);
        return panel;
    }
    private TextView label(String value) {
        TextView label = new TextView(context); label.setText(value); label.setTextColor(foreground);
        return label;
    }
    private Button button(String value, Runnable click) {
        Button button = new Button(context); button.setText(value); button.setTextColor(foreground);
        button.setOnClickListener(v -> click.run()); return button;
    }
    private DialogBuilder dialog(String title, View content) {
        OverlayMenu menu = activity.getContextMenu();
        return new DialogView.Builder(context) {
            @Override public void show() {
                DialogView view = build(menu::hide); view.setBackgroundColor(background);
                tint(view); menu.show(b -> b.setView(view));
            }
        }.setTitle(title).setView(content).setNegativeButton(android.R.string.cancel, null);
    }
    private void tint(View view) {
        if (view instanceof TextView) ((TextView) view).setTextColor(foreground);
        if (view instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++)
            tint(((ViewGroup) view).getChildAt(i));
    }

    private void configure() {
        LinearLayout content = panel();
        LumiVPortalProfiles.Profile profile = source == null ? null
                : LumiVPortalStore.read(context).get(source.profileId);
        EditText name = activity.createEditText(context);
        name.setSingleLine(true); name.setHint(text("Название портала", "Portal name"));
        name.setHintTextColor(foreground); name.setText(profile == null ? "" : profile.name);
        content.addView(name);
        content.addView(label(text("Ссылка VPortal из кабинета провайдера. ТВ-плейлист добавляется отдельно.",
                "VPortal link from your provider. Add the TV playlist separately.")));
        EditText input = activity.createEditText(context);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint("portal::[key:…]http://…/api/v1/");
        input.setHintTextColor(foreground);
        input.setText(profile == null ? "" : profile.link);
        content.addView(input);
        TextView status = label(""); content.addView(status);
        Button save = button(text("Сохранить", "Save"), () -> {});
        content.addView(save);
        save.setOnClickListener(v -> {
            final String link = input.getText().toString().trim();
            final String title = name.getText().toString().trim();
            final LumiVPortalApi client;
            try { client = new LumiVPortalApi(link); }
            catch (Exception e) { status.setText(text("Проверьте формат ссылки VPortal.", "Check the VPortal link format.")); return; }
            save.setEnabled(false); input.setEnabled(false); name.setEnabled(false);
            status.setText(text("Проверяем подключение…", "Connecting…"));
            App.get().execute(() -> client.request(new JSONObject())).main().onCompletion((data, error) -> {
                if (!active(content)) return;
                if (error != null) {
                    status.setText(text("Портал недоступен. Проверьте ссылку и подключение.", "Portal unavailable. Check the link and connection."));
                    save.setEnabled(true); input.setEnabled(true); name.setEnabled(true); return;
                }
                try {
                    LumiVPortalProfiles.Profile saved = LumiVPortalStore.save(context,
                            source == null ? null : source.profileId, title, link);
                    TvRootItem root = fragment.getRootItem();
                    FutureSupplier<?> update;
                    if (source == null) {
                        source = new LumiVPortalSource(root, saved.id); update = root.addItem(source);
                    } else update = source.updateTitles();
                    update.main().onCompletion((ignored, failure) -> {
                        if (!active(content)) return;
                        if (failure != null) {
                            status.setText(text("Не удалось обновить список", "Could not update the source list"));
                            save.setEnabled(true); input.setEnabled(true); name.setEnabled(true); return;
                        }
                        activity.getContextMenu().hide();
                        fragment.getAdapter().setParent(root);
                    });
                } catch (Exception e) {
                    status.setText(text("Не удалось сохранить портал", "Could not save portal"));
                    save.setEnabled(true); input.setEnabled(true); name.setEnabled(true);
                }
            });
        });
        if (source != null) content.addView(button(text("Удалить подключение", "Remove connection"), this::remove));
        dialog("VPortal", content).show();
    }

    private void remove() {
        if (source == null) return;
        LinearLayout content = panel();
        content.addView(label(text("Удалить портал «", "Remove portal “") + source.getName()
                + text("» из IPTV?", "” from IPTV?")));
        dialog("VPortal", content).setPositiveButton(android.R.string.ok, (d, which) -> {
            if (!fragment.isAdded() || fragment.isHidden()) return;
            TvRootItem root = fragment.getRootItem();
            root.removeItem(source).main().onSuccess(v -> {
                if (fragment.isAdded() && !fragment.isHidden()) fragment.getAdapter().setParent(root);
            });
        }).show();
    }

    private void load(Page page) {
        LinearLayout content = panel(); content.addView(label(text("Загружаем…", "Loading…")));
        dialog(page.title, content).show();
        App.get().execute(() -> api.request(page.request)).main().onCompletion((data, error) -> {
            if (!active(content)) return;
            if (error != null) {
                content.removeAllViews();
                content.addView(label(text("Не удалось загрузить. Проверьте подключение и доступ к порталу.",
                        "Could not load. Check your connection and portal access.")));
                content.addView(button(text("Повторить", "Retry"), () -> load(page)));
                content.addView(button(text("Назад", "Back"), this::back));
            } else render(page, data);
        });
    }

    private void back() {
        if (history.isEmpty()) activity.getContextMenu().hide(); else load(history.pop());
    }
    private void render(Page page, JSONObject response) {
        if ("stream".equals(response.optString("type"))) { play(response, page.title); return; }
        LinearLayout content = panel();
        LinearLayout controls = new LinearLayout(context);
        controls.addView(button(text("Назад", "Back"), this::back), new LinearLayout.LayoutParams(0, -2, 1));
        controls.addView(button(text("Подключение", "Connection"), this::configure), new LinearLayout.LayoutParams(0, -2, 1));
        content.addView(controls);
        EditText search = activity.createEditText(context); search.setSingleLine(true);
        search.setHint(text("Поиск фильмов и сериалов", "Search movies and series")); search.setHintTextColor(foreground);
        LinearLayout searchRow = new LinearLayout(context);
        searchRow.addView(search, new LinearLayout.LayoutParams(0, -2, 1));
        searchRow.addView(button(text("Найти", "Search"), () -> {
            String query = search.getText().toString().trim(); if (query.isEmpty()) return;
            try { JSONObject request = new JSONObject(); request.put("cmd", "search"); request.put("query", query);
                history.push(page); load(new Page(request, query)); } catch (Exception ignored) {}
        }));
        content.addView(searchRow);
        List<JSONObject> entries = new ArrayList<>(); List<String> names = new ArrayList<>();
        JSONArray items = response.optJSONArray("items");
        int count = 0;
        if (items != null) for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i); if (item == null) continue;
            String type = item.optString("type");
            if (!Arrays.asList("category", "multistream", "stream", "next").contains(type)) continue;
            entries.add(item);
            if (!"next".equals(type)) count++;
            names.add("next".equals(type) ? text("Следующая страница →", "Next page →")
                    : ("stream".equals(type) ? "▶ " : "▸ ") + item.optString("title", "VPortal"));
        }
        if (entries.isEmpty()) content.addView(label(text("Ничего не найдено", "No results")));
        ListView list = new ListView(context);
        list.setAdapter(new ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, names) {
            @Override public View getView(int position, View convert, ViewGroup parent) {
                TextView row = (TextView) super.getView(position, convert, parent);
                row.setTextColor(foreground); row.setTextSize(18); row.setSingleLine(false); row.setMaxLines(3);
                return row;
            }
        });
        int available = fragment.getView() == null ? 0 : fragment.getView().getHeight();
        if (available <= 0) available = context.getResources().getDisplayMetrics().heightPixels;
        int height = Math.max((int) (48 * context.getResources().getDisplayMetrics().density), (int) (available * .35f));
        content.addView(list, new LinearLayout.LayoutParams(-1, height));
        final int pageCount = count;
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (!active(content)) return;
            JSONObject item = entries.get(position);
            String type = item.optString("type");
            try {
                JSONObject request = item.optJSONObject("request");
                if ("next".equals(type)) request = LumiVPortalApi.nextRequest(page.request, item, pageCount);
                if (request != null) {
                    history.push(page);
                    load(new Page(request, "next".equals(type) ? page.title : item.optString("title", page.title)));
                } else if ("stream".equals(type)) play(item, page.title);
            } catch (Exception e) {
                Toast.makeText(context, text("Не удалось открыть элемент", "Could not open item"), Toast.LENGTH_SHORT).show();
            }
        });
        dialog(page.title, content).show();
        list.post(() -> { if (active(content)) list.requestFocus(); });
    }

    private void play(JSONObject item, String fallback) {
        String url = item.optString("url");
        if (!LumiVPortalApi.streamUrl(url)) {
            LinearLayout content = panel(); content.addView(label(text("Нет доступной ссылки на видео.", "No playable video URL.")));
            content.addView(button(text("Назад", "Back"), this::back)); dialog("VPortal", content).show(); return;
        }
        String title = item.optString("title", fallback);
        // Resolve only after a user selects a video, then use the existing player and controls.
        IntentPlayable video = new IntentPlayable(activity, Uri.parse(url)) {
            @Override public String getName() { return title; }
            @Override protected FutureSupplier<String> buildTitle(int n, BrowsableItemPrefs p) { return completed(title); }
            @Override protected FutureSupplier<String> buildSubtitle() { return completed("VPortal"); }
            @Override protected FutureSupplier<MediaMetadataCompat> loadMeta() {
                return completed(new MediaMetadataCompat.Builder()
                        .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title).build());
            }
        };
        activity.getContextMenu().hide();
        activity.getMediaServiceBinder().playItem(video);
    }
}
