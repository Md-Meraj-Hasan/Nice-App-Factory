package com.nicedev.appfactory;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final String PREFS = "nice_factory_projects";
    private static final String PROJECTS = "items";
    private LinearLayout projectList;
    private SharedPreferences preferences;
    private int ink = Color.rgb(28, 35, 51);
    private int muted = Color.rgb(104, 114, 133);
    private int accent = Color.rgb(91, 76, 232);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        renderHome();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout vertical() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        return box;
    }

    private void renderHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = vertical();
        page.setPadding(dp(22), dp(28), dp(22), dp(28));
        page.setBackgroundColor(Color.rgb(247, 248, 252));

        TextView brand = text("✦ NICE APP FACTORY", 13, accent, true);
        page.addView(brand);
        TextView headline = text("Build your next\nAndroid app.", 30, ink, true);
        LinearLayout.LayoutParams headlineParams = new LinearLayout.LayoutParams(-1, -2);
        headlineParams.topMargin = dp(18);
        page.addView(headline, headlineParams);
        TextView subtitle = text("From an idea to a real native Android project.", 15, muted, false);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(10);
        page.addView(subtitle, subParams);

        Button create = new Button(this);
        create.setText("+   Create new project");
        create.setTextColor(Color.WHITE);
        create.setAllCaps(false);
        create.setTextSize(16);
        create.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        LinearLayout.LayoutParams createParams = new LinearLayout.LayoutParams(-1, dp(56));
        createParams.topMargin = dp(26);
        page.addView(create, createParams);
        create.setOnClickListener(v -> showCreateProjectDialog());

        TextView section = text("Your projects", 20, ink, true);
        LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(-1, -2);
        sectionParams.topMargin = dp(30);
        page.addView(section, sectionParams);

        projectList = vertical();
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(-1, -2);
        listParams.topMargin = dp(12);
        page.addView(projectList, listParams);
        renderProjects();

        TextView capabilities = text("YOUR WORKSPACE", 12, accent, true);
        LinearLayout.LayoutParams capParams = new LinearLayout.LayoutParams(-1, -2);
        capParams.topMargin = dp(28);
        page.addView(capabilities, capParams);
        page.addView(text("AI Architect  ·  Visual Designer  ·  Code Studio\nLocal Build Engine  ·  Test & Repair", 14, muted, false));

        scroll.addView(page);
        setContentView(scroll);
    }

    private void showCreateProjectDialog() {
        EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setHint("e.g. My First App");
        int pad = dp(22);
        LinearLayout wrap = vertical();
        wrap.setPadding(pad, dp(8), pad, 0);
        wrap.addView(name);
        new AlertDialog.Builder(this)
            .setTitle("Create project")
            .setMessage("Start a native Android project workspace.")
            .setView(wrap)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Create", (dialog, which) -> {
                String value = name.getText().toString().trim();
                if (value.isEmpty()) value = "My First App";
                addProject(value);
            }).show();
    }

    private void addProject(String name) {
        JSONArray items;
        try { items = new JSONArray(preferences.getString(PROJECTS, "[]")); }
        catch (JSONException e) { items = new JSONArray(); }
        JSONObject item = new JSONObject();
        try {
            item.put("name", name);
            item.put("created", System.currentTimeMillis());
            items.put(item);
        } catch (JSONException ignored) { }
        preferences.edit().putString(PROJECTS, items.toString()).apply();
        renderProjects();
    }

    private void renderProjects() {
        if (projectList == null) return;
        projectList.removeAllViews();
        JSONArray items;
        try { items = new JSONArray(preferences.getString(PROJECTS, "[]")); }
        catch (JSONException e) { items = new JSONArray(); }
        if (items.length() == 0) {
            TextView empty = text("No projects yet. Create one to get started.", 14, muted, false);
            empty.setPadding(dp(16), dp(20), dp(16), dp(20));
            projectList.addView(empty);
            return;
        }
        for (int i = items.length() - 1; i >= 0; i--) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            LinearLayout card = vertical();
            card.setPadding(dp(16), dp(15), dp(16), dp(15));
            card.setBackgroundColor(Color.WHITE);
            TextView title = text(item.optString("name", "Untitled project"), 16, ink, true);
            card.addView(title);
            TextView detail = text("Native Android workspace · Setup stage", 12, muted, false);
            LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-1, -2);
            detailParams.topMargin = dp(5);
            card.addView(detail, detailParams);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.bottomMargin = dp(10);
            projectList.addView(card, cardParams);
        }
    }
}
