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
    private String activeProjectName = "";
    private SharedPreferences preferences;
    private int ink = Color.rgb(28, 35, 51);
    private int muted = Color.rgb(104, 114, 133);
    private int accent = Color.rgb(91, 76, 232);
    private int pageBg = Color.rgb(247, 248, 252);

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

    private LinearLayout page() {
        LinearLayout page = vertical();
        page.setPadding(dp(22), dp(24), dp(22), dp(28));
        page.setBackgroundColor(pageBg);
        return page;
    }

    private void addTopBar(LinearLayout page, String title, boolean showBack) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        if (showBack) {
            Button back = new Button(this);
            back.setText("‹  Projects");
            back.setAllCaps(false);
            back.setTextColor(accent);
            back.setBackgroundColor(Color.TRANSPARENT);
            bar.addView(back, new LinearLayout.LayoutParams(-2, dp(48)));
            back.setOnClickListener(v -> renderHome());
        }
        TextView heading = text(title, 18, ink, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(0, -2, 1);
        bar.addView(heading, hp);
        page.addView(bar);
    }

    private void renderHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = page();

        TextView brand = text("✦ NICE APP FACTORY", 13, accent, true);
        content.addView(brand);
        TextView headline = text("Build your next\nAndroid app.", 30, ink, true);
        LinearLayout.LayoutParams headlineParams = new LinearLayout.LayoutParams(-1, -2);
        headlineParams.topMargin = dp(18);
        content.addView(headline, headlineParams);
        TextView subtitle = text("From an idea to a real native Android project.", 15, muted, false);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(10);
        content.addView(subtitle, subParams);

        Button create = new Button(this);
        create.setText("+   Create new project");
        create.setTextColor(Color.WHITE);
        create.setAllCaps(false);
        create.setTextSize(16);
        create.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        LinearLayout.LayoutParams createParams = new LinearLayout.LayoutParams(-1, dp(56));
        createParams.topMargin = dp(26);
        content.addView(create, createParams);
        create.setOnClickListener(v -> showCreateProjectDialog());

        TextView section = text("Your projects", 20, ink, true);
        LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(-1, -2);
        sectionParams.topMargin = dp(30);
        content.addView(section, sectionParams);

        projectList = vertical();
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(-1, -2);
        listParams.topMargin = dp(12);
        content.addView(projectList, listParams);
        renderProjects();

        TextView capabilities = text("YOUR WORKSPACE", 12, accent, true);
        LinearLayout.LayoutParams capParams = new LinearLayout.LayoutParams(-1, -2);
        capParams.topMargin = dp(28);
        content.addView(capabilities, capParams);
        content.addView(text("AI Architect  ·  Visual Designer  ·  Code Studio\nLocal Build Engine  ·  Test & Repair", 14, muted, false));

        scroll.addView(content);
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
            .setPositiveButton("Continue", (dialog, which) -> {
                String value = name.getText().toString().trim();
                if (value.isEmpty()) value = "My First App";
                chooseProjectType(value);
            }).show();
    }

    private void chooseProjectType(String name) {
        final String[] types = {"Business", "Education", "Media", "Social", "E-commerce", "Utility", "Game", "Other"};
        new AlertDialog.Builder(this).setTitle("Choose app category")
            .setItems(types, (dialog, which) -> addProject(name, types[which]))
            .setNegativeButton("Cancel", null).show();
    }

    private void addProject(String name, String appType) {
        JSONArray items;
        try { items = new JSONArray(preferences.getString(PROJECTS, "[]")); }
        catch (JSONException e) { items = new JSONArray(); }
        JSONObject item = new JSONObject();
        try {
            item.put("name", name);
            item.put("created", System.currentTimeMillis());
            item.put("appType", appType);
            item.put("packageName", "com.example." + safePackagePart(name));
        } catch (JSONException ignored) { }
        items.put(item);
        preferences.edit().putString(PROJECTS, items.toString()).apply();
        renderProjects();
        openWorkspace(name);
    }

    private String safePackagePart(String value) {
        String part = value.toLowerCase().replaceAll("[^a-z0-9]+", "");
        if (part.isEmpty() || !Character.isLetter(part.charAt(0))) part = "myapp";
        return part;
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
            String name = item.optString("name", "Untitled project");
            LinearLayout card = vertical();
            card.setPadding(dp(16), dp(15), dp(16), dp(15));
            card.setBackgroundColor(Color.WHITE);
            TextView title = text(name, 16, ink, true);
            card.addView(title);
            TextView detail = text("Native Android project  ·  Tap to open workspace", 12, muted, false);
            LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-1, -2);
            detailParams.topMargin = dp(5);
            card.addView(detail, detailParams);
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> openWorkspace(name));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.bottomMargin = dp(10);
            projectList.addView(card, cardParams);
        }
    }

    private void openWorkspace(String projectName) {
        activeProjectName = projectName;
        JSONObject project = findProject(projectName);
        String packageName = project == null ? "com.example.myapp" : project.optString("packageName", "com.example.myapp");
        String appType = project == null ? "Not selected" : project.optString("appType", "Not selected");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = page();
        addTopBar(content, "Project Workspace", true);

        TextView name = text(projectName, 27, ink, true);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-1, -2);
        nameParams.topMargin = dp(24);
        content.addView(name, nameParams);
        TextView intro = text("Your native Android project workspace", 14, muted, false);
        content.addView(intro);

        addInfoCard(content, "APPLICATION ID", packageName);
        addInfoCard(content, "APP CATEGORY", appType);

        Button manage = new Button(this);
        manage.setText("Project settings  ·  Rename / Duplicate / Delete");
        manage.setAllCaps(false);
        LinearLayout.LayoutParams manageParams = new LinearLayout.LayoutParams(-1, dp(48));
        manageParams.topMargin = dp(16);
        content.addView(manage, manageParams);
        manage.setOnClickListener(v -> showProjectManagement(projectName));

        TextView toolsTitle = text("Build your app", 20, ink, true);
        LinearLayout.LayoutParams toolsParams = new LinearLayout.LayoutParams(-1, -2);
        toolsParams.topMargin = dp(24);
        content.addView(toolsTitle, toolsParams);

        addWorkspaceTool(content, "✦  AI Architect", "Describe your idea and plan app screens and features.", "AI planning tools are the next implementation stage.");
        addWorkspaceTool(content, "▦  Visual Designer", "Plan screens, layouts and reusable UI components.", "Visual Designer workspace is being built.");
        addWorkspaceTool(content, "{ }  Code Studio", "Work with native Android source files.", "Professional code editor is the next implementation stage.");
        addWorkspaceTool(content, "▶  Local Build Engine", "Prepare and build an installable Android APK on this device.", "Local build engine is not available yet; this screen does not claim an APK has been built.");
        addWorkspaceTool(content, "✓  Test & Repair", "Run checks and diagnose project or build errors.", "Automated testing and repair tools are planned.");

        TextView note = text("Project data is saved on this device. Build and editor actions will become active as their engines are implemented.", 12, muted, false);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(18);
        content.addView(note, noteParams);

        scroll.addView(content);
        setContentView(scroll);
    }

    private JSONObject findProject(String projectName) {
        try {
            JSONArray items = new JSONArray(preferences.getString(PROJECTS, "[]"));
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                if (item != null && projectName.equals(item.optString("name"))) return item;
            }
        } catch (JSONException ignored) { }
        return null;
    }

    private void addInfoCard(LinearLayout parent, String label, String value) {
        LinearLayout card = vertical();
        card.setPadding(dp(15), dp(13), dp(15), dp(13));
        card.setBackgroundColor(Color.WHITE);
        TextView labelView = text(label, 10, accent, true);
        card.addView(labelView);
        TextView valueView = text(value, 14, ink, true);
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1, -2);
        vp.topMargin = dp(5);
        card.addView(valueView, vp);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(12);
        parent.addView(card, cp);
    }

    private void addWorkspaceTool(LinearLayout parent, String title, String description, String status) {
        LinearLayout card = vertical();
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackgroundColor(Color.WHITE);
        card.addView(text(title, 16, ink, true));
        TextView desc = text(description, 13, muted, false);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.topMargin = dp(6);
        card.addView(desc, dp);
        TextView state = text(status, 11, accent, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(10);
        card.addView(state, sp);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(10);
        parent.addView(card, cp);
    }

    private void showProjectManagement(String project) {
        String[] actions = {"Rename project", "Duplicate project", "Delete project"};
        new AlertDialog.Builder(this).setTitle("Project management").setItems(actions, (d, which) -> {
            if (which == 0) renameProject(project);
            else if (which == 1) duplicateProject(project);
            else new AlertDialog.Builder(this).setTitle("Delete project?")
                .setMessage("This permanently removes the project from this device.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (x, y) -> deleteProject(project)).show();
        }).show();
    }

    private JSONArray readProjects() {
        try { return new JSONArray(preferences.getString(PROJECTS, "[]")); }
        catch (JSONException e) { return new JSONArray(); }
    }

    private void renameProject(String oldName) {
        EditText input = new EditText(this);
        input.setText(oldName);
        new AlertDialog.Builder(this).setTitle("Rename project").setView(input)
            .setNegativeButton("Cancel", null).setPositiveButton("Save", (d, w) -> {
                String newName = input.getText().toString().trim();
                if (newName.isEmpty() || newName.equals(oldName)) return;
                JSONArray items = readProjects();
                for (int i = 0; i < items.length(); i++) {
                    JSONObject obj = items.optJSONObject(i);
                    if (obj != null && oldName.equals(obj.optString("name"))) {
                        try { obj.put("name", newName); obj.put("packageName", "com.example." + safePackagePart(newName)); }
                        catch (JSONException ignored) { }
                    }
                }
                preferences.edit().putString(PROJECTS, items.toString()).apply();
                renderHome();
            }).show();
    }

    private void duplicateProject(String project) {
        JSONObject original = findProject(project);
        if (original == null) return;
        JSONArray items = readProjects();
        String copy = project + " Copy";
        try {
            JSONObject clone = new JSONObject(original.toString());
            clone.put("name", copy);
            clone.put("created", System.currentTimeMillis());
            clone.put("packageName", "com.example." + safePackagePart(copy));
            items.put(clone);
        } catch (JSONException ignored) { return; }
        preferences.edit().putString(PROJECTS, items.toString()).apply();
        renderHome();
    }

    private void deleteProject(String project) {
        JSONArray old = readProjects();
        JSONArray kept = new JSONArray();
        for (int i = 0; i < old.length(); i++) {
            JSONObject obj = old.optJSONObject(i);
            if (obj != null && !project.equals(obj.optString("name"))) kept.put(obj);
        }
        preferences.edit().putString(PROJECTS, kept.toString()).apply();
        renderHome();
    }

    @Override public void onBackPressed() {
        renderHome();
    }
}
