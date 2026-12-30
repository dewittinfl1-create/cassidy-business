package com.dewitt.cassidybusiness;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.DownloadListener;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Cassidy Business v1.0 — the customer-facing storefront shell for
 * DeWitt Digital & Creative Services / DeWitt Printables (SCOPE.md).
 *
 * Five sections: Shop, Services, Order, Chat, About. Native sections
 * work fully offline with cached catalog basics; the live website and
 * Beacons storefront embed in a hardened WebView for the full catalog,
 * checkout and the website chat. The order form hands off to the
 * customer's own email app (backend deferred; no third-party form
 * service holds customer data) and drafts persist on-device only.
 * Bilingual EN/ES with a persistent manual toggle.
 */
public class MainActivity extends Activity {

    private static final String SITE_URL = "https://dewittinfl1-create.github.io/";
    private static final String ORDER_EMAIL = "dewitt3089@hotmail.com";
    private static final String PREFS = "cassidy_business";
    private static final String KEY_ES = "lang_es";
    private static final String KEY_DRAFTS = "order_drafts";

    private static final int TAB_SHOP = 0;
    private static final int TAB_SERVICES = 1;
    private static final int TAB_ORDER = 2;
    private static final int TAB_CHAT = 3;
    private static final int TAB_ABOUT = 4;

    private static final int C_BG = Color.parseColor("#0d1520");
    private static final int C_PANEL = Color.parseColor("#16222f");
    private static final int C_TEXT = Color.parseColor("#f2f7fc");
    private static final int C_SUB = Color.parseColor("#9fb4c8");
    private static final int C_ACCENT = Color.parseColor("#e8b64c");
    private static final int C_ON_ACCENT = Color.parseColor("#1a1405");

    private SharedPreferences prefs;
    private boolean es;
    private Copy c;
    private int tab = TAB_SHOP;
    private int preselect = -1;

    private FrameLayout content;
    private LinearLayout tabBar;
    private TextView taglineView;
    private Button langButton;
    private WebView webView;
    private boolean webShowing;

    // order form fields (rebuilt per render; values kept here across tabs)
    private String formWhat = null;
    private String formName = "";
    private String formEmail = "";
    private String formDetails = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (prefs.contains(KEY_ES)) {
            es = prefs.getBoolean(KEY_ES, false);
        } else {
            // First visit only: device locale is a hint, never a lock.
            es = "es".equals(Locale.getDefault().getLanguage());
        }
        c = new Copy(es);
        setContentView(buildShell());
        showTab(TAB_SHOP);
    }

    // ---------------------------------------------------------------- shell

    private View buildShell() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(C_BG);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(6));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView title = text("Cassidy Business", 22, C_TEXT, true);
        taglineView = text(c.tagline(), 12, C_SUB, false);
        titleCol.addView(title);
        titleCol.addView(taglineView);
        header.addView(titleCol);

        langButton = smallButton(c.langToggle());
        langButton.setOnClickListener(v -> {
            es = !es;
            prefs.edit().putBoolean(KEY_ES, es).apply();
            c = new Copy(es);
            taglineView.setText(c.tagline());
            langButton.setText(c.langToggle());
            buildTabBar();
            showTab(tab);
        });
        header.addView(langButton);
        root.addView(header);

        content = new FrameLayout(this);
        content.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(content);

        tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setBackgroundColor(C_PANEL);
        tabBar.setPadding(dp(4), dp(6), dp(4), dp(10));
        root.addView(tabBar);
        buildTabBar();
        return root;
    }

    private void buildTabBar() {
        tabBar.removeAllViews();
        String[] labels = {c.tabShop(), c.tabServices(), c.tabOrder(), c.tabChat(), c.tabAbout()};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setTextSize(13);
            b.setAllCaps(false);
            b.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            boolean selected = idx == tab && !webShowing;
            b.setTextColor(selected ? C_ON_ACCENT : C_TEXT);
            b.setBackground(pill(selected ? C_ACCENT : Color.TRANSPARENT));
            b.setOnClickListener(v -> showTab(idx));
            tabBar.addView(b);
        }
    }

    private void showTab(int idx) {
        tab = idx;
        webShowing = false;
        content.removeAllViews();
        buildTabBar();
        switch (idx) {
            case TAB_SHOP:     content.addView(scroll(shopView())); break;
            case TAB_SERVICES: content.addView(scroll(servicesView())); break;
            case TAB_ORDER:    content.addView(scroll(orderView())); break;
            case TAB_CHAT:     content.addView(chatView()); break;
            case TAB_ABOUT:    content.addView(scroll(aboutView())); break;
        }
    }

    // ---------------------------------------------------------------- shop

    private View shopView() {
        LinearLayout col = column();
        col.addView(text(c.shopTitle(), 20, C_TEXT, true));
        col.addView(spacer(6));
        col.addView(text(c.shopIntro(), 14, C_SUB, false));
        col.addView(spacer(12));
        Button live = accentButton(c.openLiveShop());
        live.setOnClickListener(v -> openWeb(SITE_URL));
        col.addView(live);
        col.addView(spacer(14));
        for (Catalog.Item item : Catalog.SHOP_HIGHLIGHTS) {
            col.addView(itemCard(item, c.seeItLive(), v -> openWeb(SITE_URL)));
            col.addView(spacer(10));
        }
        col.addView(text(c.shopNote(), 12, C_SUB, false));
        return col;
    }

    // ------------------------------------------------------------ services

    private View servicesView() {
        LinearLayout col = column();
        col.addView(text(c.servicesTitle(), 20, C_TEXT, true));
        col.addView(spacer(6));
        col.addView(text(c.servicesIntro(), 14, C_SUB, false));
        col.addView(spacer(14));
        for (int i = 0; i < Catalog.SERVICES.length; i++) {
            final int idx = i;
            col.addView(itemCard(Catalog.SERVICES[i], c.orderThis(), v -> {
                preselect = idx;
                formWhat = null;
                showTab(TAB_ORDER);
            }));
            col.addView(spacer(10));
        }
        Button live = accentButton(c.openLiveServices());
        live.setOnClickListener(v -> openWeb(SITE_URL));
        col.addView(live);
        col.addView(spacer(12));
        col.addView(text(c.servicesNote(), 12, C_SUB, false));
        return col;
    }

    private View itemCard(Catalog.Item item, String actionLabel, View.OnClickListener action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(pill(C_PANEL));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = text(item.name(es), 16, C_TEXT, true);
        name.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(name);
        row.addView(text(item.price, 16, C_ACCENT, true));
        card.addView(row);
        card.addView(spacer(4));
        card.addView(text(item.blurb(es), 13, C_SUB, false));
        card.addView(spacer(8));
        Button b = smallButton(actionLabel);
        b.setOnClickListener(action);
        card.addView(b);
        return card;
    }

    // --------------------------------------------------------------- order

    private List<String> orderChoices() {
        List<String> out = new ArrayList<>();
        for (Catalog.Item s : Catalog.SERVICES) out.add(s.name(es) + " — " + s.price);
        out.add(es ? "Un imprimible / descarga" : "A printable download");
        out.add(es ? "Otra cosa / pregunta" : "Something else / a question");
        return out;
    }

    private View orderView() {
        LinearLayout col = column();
        col.addView(text(c.orderTitle(), 20, C_TEXT, true));
        col.addView(spacer(6));
        col.addView(text(c.orderIntro(), 14, C_SUB, false));
        col.addView(spacer(14));

        col.addView(text(c.fieldWhat(), 13, C_ACCENT, true));
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, orderChoices());
        spinner.setAdapter(adapter);
        spinner.setBackground(pill(C_PANEL));
        spinner.setPadding(dp(10), dp(8), dp(10), dp(8));
        int sel = preselect >= 0 ? preselect : 0;
        if (formWhat != null) {
            int at = orderChoices().indexOf(formWhat);
            if (at >= 0) sel = at;
        }
        spinner.setSelection(sel);
        col.addView(spinner);
        col.addView(spacer(12));

        col.addView(text(c.fieldName(), 13, C_ACCENT, true));
        EditText name = field(formName, false);
        col.addView(name);
        col.addView(spacer(12));

        col.addView(text(c.fieldEmail(), 13, C_ACCENT, true));
        EditText email = field(formEmail, false);
        email.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        col.addView(email);
        col.addView(spacer(12));

        col.addView(text(c.fieldDetails(), 13, C_ACCENT, true));
        EditText details = field(formDetails, true);
        col.addView(details);
        col.addView(spacer(16));

        Button send = accentButton(c.sendByEmail());
        send.setOnClickListener(v -> {
            captureForm(spinner, name, email, details);
            if (formName.trim().isEmpty() || formEmail.trim().isEmpty()
                    || formDetails.trim().isEmpty()) {
                toast(c.needFields());
                return;
            }
            sendOrderEmail();
        });
        col.addView(send);
        col.addView(spacer(10));

        Button save = smallButton(c.saveDraft());
        save.setOnClickListener(v -> {
            captureForm(spinner, name, email, details);
            saveDraft();
            toast(c.draftSaved());
            showTab(TAB_ORDER);
        });
        col.addView(save);

        JSONArray drafts = loadDrafts();
        if (drafts.length() > 0) {
            col.addView(spacer(18));
            col.addView(text(c.draftsTitle(), 15, C_TEXT, true));
            col.addView(spacer(8));
            for (int i = drafts.length() - 1; i >= 0; i--) {
                JSONObject d = drafts.optJSONObject(i);
                if (d == null) continue;
                col.addView(draftRow(d, i));
                col.addView(spacer(8));
            }
        }
        return col;
    }

    private View draftRow(JSONObject d, int index) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(pill(C_PANEL));
        card.setPadding(dp(14), dp(10), dp(14), dp(10));
        String when = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                .format(new Date(d.optLong("ts")));
        card.addView(text(d.optString("what"), 14, C_TEXT, true));
        card.addView(text(when + " · " + d.optString("name"), 12, C_SUB, false));
        card.addView(spacer(6));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button load = smallButton(c.loadDraft());
        load.setOnClickListener(v -> {
            formWhat = d.optString("what");
            formName = d.optString("name");
            formEmail = d.optString("email");
            formDetails = d.optString("details");
            preselect = -1;
            showTab(TAB_ORDER);
        });
        Button del = smallButton(c.deleteDraft());
        del.setOnClickListener(v -> {
            JSONArray drafts = loadDrafts();
            JSONArray kept = new JSONArray();
            for (int i = 0; i < drafts.length(); i++) {
                if (i != index) kept.put(drafts.optJSONObject(i));
            }
            prefs.edit().putString(KEY_DRAFTS, kept.toString()).apply();
            showTab(TAB_ORDER);
        });
        row.addView(load);
        row.addView(spacerW(8));
        row.addView(del);
        card.addView(row);
        return card;
    }

    private void captureForm(Spinner spinner, EditText name, EditText email, EditText details) {
        Object picked = spinner.getSelectedItem();
        formWhat = picked == null ? "" : picked.toString();
        formName = name.getText().toString();
        formEmail = email.getText().toString();
        formDetails = details.getText().toString();
    }

    private void saveDraft() {
        JSONArray drafts = loadDrafts();
        JSONObject d = new JSONObject();
        try {
            d.put("what", formWhat == null ? "" : formWhat);
            d.put("name", formName);
            d.put("email", formEmail);
            d.put("details", formDetails);
            d.put("ts", System.currentTimeMillis());
        } catch (JSONException ignored) {
            // Local draft only; a failed put simply saves nothing new.
        }
        drafts.put(d);
        prefs.edit().putString(KEY_DRAFTS, drafts.toString()).apply();
    }

    private JSONArray loadDrafts() {
        try {
            return new JSONArray(prefs.getString(KEY_DRAFTS, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private void sendOrderEmail() {
        String subject = c.orderSubjectTag() + " " + formWhat + " — " + formName.trim();
        String body = c.orderBodyIntro() + "\n" + formWhat + "\n\n"
                + c.orderBodyName() + ": " + formName.trim() + "\n"
                + c.orderBodyEmail() + ": " + formEmail.trim() + "\n"
                + c.orderBodyLang() + "\n\n"
                + c.orderBodyDetails() + ":\n" + formDetails.trim() + "\n";
        Intent intent = new Intent(Intent.ACTION_SENDTO,
                Uri.parse("mailto:" + ORDER_EMAIL));
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            toast(c.noEmailApp());
        }
    }

    // ---------------------------------------------------------------- chat

    private View chatView() {
        LinearLayout col = column();
        col.addView(text(c.chatTitle(), 20, C_TEXT, true));
        col.addView(spacer(6));
        col.addView(text(c.chatIntro(), 14, C_SUB, false));
        col.addView(spacer(12));
        Button open = accentButton(c.openLiveShop());
        open.setOnClickListener(v -> openWeb(SITE_URL));
        col.addView(open);
        col.addView(spacer(10));
        Button mail = smallButton(c.emailUs());
        mail.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO,
                    Uri.parse("mailto:" + ORDER_EMAIL));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                toast(c.noEmailApp());
            }
        });
        col.addView(mail);
        return scroll(col);
    }

    // --------------------------------------------------------------- about

    private View aboutView() {
        LinearLayout col = column();
        col.addView(text(c.aboutTitle(), 20, C_TEXT, true));
        col.addView(spacer(8));
        col.addView(text(c.aboutBody(), 14, C_TEXT, false));
        col.addView(spacer(16));
        col.addView(text(c.contactTitle(), 16, C_TEXT, true));
        col.addView(spacer(8));
        Button mail = accentButton(c.emailUs());
        mail.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO,
                    Uri.parse("mailto:" + ORDER_EMAIL));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                toast(c.noEmailApp());
            }
        });
        col.addView(mail);
        col.addView(spacer(10));
        Button site = smallButton(c.openWebsite());
        site.setOnClickListener(v -> openWeb(SITE_URL));
        col.addView(site);
        col.addView(spacer(18));
        col.addView(text(c.privacyTitle(), 16, C_TEXT, true));
        col.addView(spacer(6));
        col.addView(text(c.privacyBody(), 13, C_SUB, false));
        col.addView(spacer(18));
        col.addView(text(c.versionLine(), 12, C_SUB, false));
        return col;
    }

    // ----------------------------------------------------------------- web

    private boolean online() {
        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        android.net.Network net = cm.getActiveNetwork();
        if (net == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(net);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void openWeb(String url) {
        if (!online()) {
            webShowing = true;
            content.removeAllViews();
            buildTabBar();
            LinearLayout col = column();
            col.addView(text(c.offlineTitle(), 20, C_TEXT, true));
            col.addView(spacer(8));
            col.addView(text(c.offlineBody(), 14, C_SUB, false));
            col.addView(spacer(14));
            Button retry = accentButton(c.retry());
            retry.setOnClickListener(v -> openWeb(url));
            col.addView(retry);
            col.addView(spacer(10));
            Button back = smallButton(c.back());
            back.setOnClickListener(v -> showTab(tab));
            col.addView(back);
            content.addView(scroll(col));
            return;
        }

        webShowing = true;
        content.removeAllViews();
        buildTabBar();

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(12), dp(6), dp(12), dp(6));
        Button back = smallButton(c.back());
        back.setOnClickListener(v -> {
            if (webView != null && webView.canGoBack()) webView.goBack();
            else showTab(tab);
        });
        bar.addView(back);
        TextView status = text(c.loading(), 12, C_SUB, false);
        status.setPadding(dp(12), 0, 0, 0);
        bar.addView(status);
        wrap.addView(bar);

        webView = new WebView(this);
        webView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);           // the live site needs it
        s.setDomStorageEnabled(true);           // site/cart state
        s.setAllowFileAccess(false);            // security baseline:
        s.setAllowContentAccess(false);         // no local file/content
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSafeBrowsingEnabled(true);
        // No JavaScript bridges are added in v1, by design.

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri uri = req.getUrl();
                String scheme = uri.getScheme() == null ? "" : uri.getScheme();
                if (scheme.equals("mailto") || scheme.equals("tel")
                        || scheme.equals("sms")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (ActivityNotFoundException ignored) {
                        // No handler on this phone; stay put.
                    }
                    return true;
                }
                if (!scheme.equals("https")) {
                    // Fail closed on cleartext and exotic schemes.
                    return true;
                }
                String host = uri.getHost() == null ? "" : uri.getHost();
                if (host.equals("dewittinfl1-create.github.io")
                        || host.equals("beacons.ai") || host.endsWith(".beacons.ai")) {
                    return false; // our storefront stays in-app
                }
                // Anything else (payment auth, social, downloads) hands
                // off to the customer's real browser.
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (ActivityNotFoundException ignored) {
                    // No browser; stay put.
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                status.setText("");
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest req,
                                        WebResourceError error) {
                if (req.isForMainFrame()) status.setText(c.webError());
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler,
                                           SslError error) {
                handler.cancel(); // fail closed, always
                status.setText(c.webError());
            }
        });
        webView.setDownloadListener((dlUrl, userAgent, disposition, mime, length) -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(dlUrl)));
            } catch (ActivityNotFoundException ignored) {
                // Nothing can open it here; the customer keeps the page.
            }
        });

        wrap.addView(webView);
        content.addView(wrap);
        webView.loadUrl(url);
    }

    @Override
    public void onBackPressed() {
        if (webShowing && webView != null && webView.canGoBack()) {
            webView.goBack();
        } else if (webShowing) {
            showTab(tab);
        } else if (tab != TAB_SHOP) {
            showTab(TAB_SHOP);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    // -------------------------------------------------------------- helpers

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout column() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(10), dp(16), dp(20));
        return col;
    }

    private ScrollView scroll(View inner) {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.addView(inner);
        return sv;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    private GradientDrawable pill(int fill) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(14));
        return d;
    }

    private Button accentButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setTextColor(C_ON_ACCENT);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(pill(C_ACCENT));
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        return b;
    }

    private Button smallButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setTextColor(C_ACCENT);
        b.setBackground(pill(C_PANEL));
        b.setPadding(dp(14), dp(8), dp(14), dp(8));
        return b;
    }

    private EditText field(String value, boolean multiline) {
        EditText e = new EditText(this);
        e.setText(value);
        e.setTextSize(15);
        e.setTextColor(C_TEXT);
        e.setHintTextColor(C_SUB);
        e.setBackground(pill(C_PANEL));
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (multiline) {
            e.setMinLines(4);
            e.setGravity(Gravity.TOP | Gravity.START);
            e.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }
        return e;
    }

    private View spacer(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(h)));
        return v;
    }

    private View spacerW(int w) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(w), dp(1)));
        return v;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}
