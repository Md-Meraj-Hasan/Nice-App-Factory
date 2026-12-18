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
import android.content.Intent;
import android.net.Uri;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);            cardParams.bottomMargin = dp(10);            projectList.addView(card, cardParams);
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

        addActionTool(content, "▣  App Templates", "Start from ready-made native app blueprints for common app types.", v -> applyProjectTemplate(projectName));
        addActionTool(content, "⚙  Build Configuration", "Set app ID, version, and Android SDK targets for generated projects.", v -> editBuildConfiguration(projectName));
        addActionTool(content, "♧  App Permissions", "Choose Android permissions and include them in the generated manifest.", v -> editAppPermissions(projectName));
        addActionTool(content, "◷  Version History", "Create restore points before major changes and roll back project data.", v -> openVersionHistory(projectName));

        addActionTool(content, "▤  Screen Manager", "Add, edit, reorder and remove planned app screens.", v -> manageScreens(projectName));
        addActionTool(content, "⌕  Code Tools", "Find and replace code, format indentation and run source checks.", v -> openCodeTools(projectName));
        addActionTool(content, "⚙  Project Inspector", "Inspect generated files, manifest, resources and source readiness.", v -> inspectGeneratedProject(projectName));
        addActionTool(content, "▧  Sync Library Assets", "Copy imported images, fonts and media into this project.", v -> syncLibraryAssets(projectName));
        addActionTool(content, "✦  AI Architect", "Describe your app idea, users, screens and core features.", v -> openArchitect(projectName));
        addActionTool(content, "▦  Visual Designer", "Add native UI components to your screen blueprint.", v -> openDesigner(projectName));
        addActionTool(content, "{ }  Code Studio", "Edit and save the generated native Java activity source.", v -> openCodeStudio(projectName));
        addActionTool(content, "▤  Data & Logic Studio", "Define app data fields and workflow rules.", v -> openDataStudio(projectName));
        addActionTool(content, "✓  Test & Repair", "Run local structural checks on the saved project blueprint and source.", v -> runProjectChecks(projectName));
        addActionTool(content, "▣  Generate Native Project", "Write a portable Android Gradle project folder into app-private storage.", v -> generateNativeProject(projectName));
        addActionTool(content, "▣  Project File Manager", "Browse and inspect files generated for this project.", v -> openProjectFiles(projectName));
        addActionTool(content, "▦  Libraries & Assets", "Reusable UI components, Java snippets and imported assets.", v -> openLibraries());
        addActionTool(content, "⌘  Dependency Library", "Manage AndroidX and Maven dependencies.", v -> openDependencyLibrary(projectName));
        addActionTool(content, "▤  Native Layout XML", "Build Android XML from the visual component plan.", v -> previewLayoutXml(projectName));
        addActionTool(content, "⇧  Export Project ZIP", "Export generated project files to a ZIP archive.", v -> exportProjectZip(projectName));
        addActionTool(content, "⇩  Import Project ZIP", "Restore project files from a ZIP archive.", v -> importProjectZip(projectName));
        addActionTool(content, "▶  Local Build Engine", "Prepare an installable Android APK.", v -> showBuildStatus());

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


    private String dataKey(String project, String suffix) {
        return "project_" + safePackagePart(project) + "_" + suffix;
    }

    private String loadData(String project, String suffix, String fallback) {
        return preferences.getString(dataKey(project, suffix), fallback);
    }

    private void saveData(String project, String suffix, String value) {
        preferences.edit().putString(dataKey(project, suffix), value).apply();
    }

    private EditText editor(String hint, String value, int lines) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setGravity(Gravity.TOP | Gravity.START);
        e.setMinLines(lines);
        e.setTextSize(14);
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        return e;
    }

    private void editBuildConfiguration(String project) {
        JSONObject p=findProject(project);
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),0);
        EditText appId=editor("com.example.myapp",p==null?"com.example.myapp":p.optString("packageName","com.example.myapp"),2);
        EditText versionName=editor("1.0.0",loadData(project,"versionName","1.0.0"),2);
        EditText versionCode=editor("1",loadData(project,"versionCode","1"),2);
        EditText minSdk=editor("26",loadData(project,"minSdk","26"),2);
        EditText targetSdk=editor("35",loadData(project,"targetSdk","35"),2);
        form.addView(text("Application ID",12,accent,true));form.addView(appId);
        form.addView(text("Version name",12,accent,true));form.addView(versionName);
        form.addView(text("Version code",12,accent,true));form.addView(versionCode);
        form.addView(text("Minimum SDK",12,accent,true));form.addView(minSdk);
        form.addView(text("Target SDK",12,accent,true));form.addView(targetSdk);
        new AlertDialog.Builder(this).setTitle("Build Configuration").setView(form)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                String id=appId.getText().toString().trim(),vn=versionName.getText().toString().trim();
                int vc=parseBoundedInt(versionCode.getText().toString(),1,1,2000000000);
                int min=parseBoundedInt(minSdk.getText().toString(),26,21,35);
                int target=parseBoundedInt(targetSdk.getText().toString(),35,min,35);
                if(!id.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)+")||vn.isEmpty()){toast("Invalid application ID or version name.");return;}
                JSONArray projects=readProjects();
                for(int i=0;i<projects.length();i++){JSONObject item=projects.optJSONObject(i);if(item!=null&&project.equals(item.optString("name")))try{item.put("packageName",id);}catch(JSONException ignored){}}
                preferences.edit().putString(PROJECTS,projects.toString()).apply();
                saveData(project,"versionName",vn);saveData(project,"versionCode",String.valueOf(vc));
                saveData(project,"minSdk",String.valueOf(min));saveData(project,"targetSdk",String.valueOf(target));
                toast("Build settings saved. Regenerate the project to apply.");
            }).show();
    }

    private int parseBoundedInt(String value,int fallback,int min,int max) {
        try{return Math.max(min,Math.min(max,Integer.parseInt(value.trim())));}catch(Exception e){return fallback;}
    }

    private void editAppPermissions(String project) {
        final String[] permissions={"android.permission.INTERNET","android.permission.ACCESS_NETWORK_STATE","android.permission.CAMERA","android.permission.RECORD_AUDIO","android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION","android.permission.POST_NOTIFICATIONS","android.permission.VIBRATE","android.permission.READ_CONTACTS","android.permission.CALL_PHONE","android.permission.READ_MEDIA_IMAGES","android.permission.READ_MEDIA_VIDEO","android.permission.READ_MEDIA_AUDIO"};
        java.util.HashSet<String> selected=new java.util.HashSet<>();
        for(String item:loadData(project,"permissions","").split("\\n"))if(!item.trim().isEmpty())selected.add(item.trim());
        boolean[] checked=new boolean[permissions.length];for(int i=0;i<permissions.length;i++)checked[i]=selected.contains(permissions[i]);
        new AlertDialog.Builder(this).setTitle("App Permissions")
            .setMultiChoiceItems(permissions,checked,(d,w,on)->{if(on)selected.add(permissions[w]);else selected.remove(permissions[w]);})
            .setNeutralButton("Add custom",(d,w)->{
                EditText custom=editor("android.permission.YOUR_PERMISSION","",2);
                new AlertDialog.Builder(this).setTitle("Custom permission").setView(custom).setNegativeButton("Cancel",null)
                    .setPositiveButton("Add",(x,y)->{String value=custom.getText().toString().trim();if(value.matches("android\\.permission\\.[A-Z0-9_]+"))selected.add(value);saveData(project,"permissions",android.text.TextUtils.join("\\n",selected));editAppPermissions(project);}).show();
            }).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                saveData(project,"permissions",android.text.TextUtils.join("\\n",selected));toast(selected.size()+" permission(s) saved. Regenerate project to apply.");
            }).show();
    }

    private void openVersionHistory(String project) {
        JSONArray historyValue;try{historyValue=new JSONArray(loadData(project,"history","[]"));}catch(JSONException e){historyValue=new JSONArray();}final JSONArray history=historyValue;
        String[] actions={"Create restore point","Restore a previous version","Clear restore points"};
        new AlertDialog.Builder(this).setTitle("Version History · "+history.length()+" point(s)").setItems(actions,(d,w)->{
            if(w==0){
                try{
                    JSONObject point=new JSONObject(),data=new JSONObject();point.put("created",System.currentTimeMillis());
                    for(String field:projectDataFields())data.put(field,loadData(project,field,""));
                    point.put("data",data);history.put(point);while(history.length()>10)history.remove(0);
                    saveData(project,"history",history.toString());toast("Restore point created.");
                }catch(JSONException e){toast("Could not create restore point.");}
            }else if(w==1)restoreVersionPoint(project,history);else{saveData(project,"history","[]");toast("Restore points cleared.");}
        }).setNegativeButton("Close",null).show();
    }

    private void restoreVersionPoint(String project,JSONArray history) {
        if(history.length()==0){toast("No restore points available.");return;}
        String[] labels=new String[history.length()];
        for(int i=0;i<history.length();i++){JSONObject p=history.optJSONObject(i);long t=p==null?0:p.optLong("created");labels[i]="Restore point "+(i+1)+" · "+android.text.format.DateFormat.format("yyyy-MM-dd HH:mm",t);}
        new AlertDialog.Builder(this).setTitle("Choose restore point").setItems(labels,(d,w)->{
            JSONObject point=history.optJSONObject(w),data=point==null?null:point.optJSONObject("data");
            if(data==null){toast("Invalid restore point.");return;}
            JSONArray names=data.names();if(names!=null)for(int i=0;i<names.length();i++){String key=names.optString(i);saveData(project,key,data.optString(key,""));}
            toast("Project data restored. Regenerate native files to apply.");
        }).setNegativeButton("Cancel",null).show();
    }

    private void openArchitect(String project) {
        LinearLayout box = vertical();
        box.setPadding(dp(18), dp(8), dp(18), 0);
        EditText brief = editor("What should this app do?", loadData(project, "brief", ""), 5);
        EditText screens = editor("Screens (one per line):\nHome\nSettings", loadData(project, "screens", "Home\nSettings"), 4);
        EditText features = editor("Core features (one per line)", loadData(project, "features", ""), 4);
        box.addView(text("APP IDEA & REQUIREMENTS", 11, accent, true));
        box.addView(brief);
        box.addView(text("SCREEN PLAN", 11, accent, true));
        box.addView(screens);
        box.addView(text("FEATURE PLAN", 11, accent, true));
        box.addView(features);
        new AlertDialog.Builder(this).setTitle("AI Architect · Project brief").setView(box)
            .setNegativeButton("Cancel", null).setPositiveButton("Save plan", (d,w) -> {
                saveData(project, "brief", brief.getText().toString());
                saveData(project, "screens", screens.getText().toString());
                saveData(project, "features", features.getText().toString());
                toast("Project plan saved on this device.");
            }).show();
    }

    private void applyProjectTemplate(String project) {
        String[] names = {"Business / Company", "Education / Courses", "Media / Video", "E-commerce / Shop", "Social / Community", "Utility / Tools", "Game / Casual"};        new AlertDialog.Builder(this).setTitle("Choose a starter template").setItems(names, (d, which) -> {
            String brief, screens, features, schema, rules;            JSONArray design = new JSONArray();
            if (which == 0) {
                brief = "A business app with company information, services, customer enquiries and contact details.";
                screens = "Home\nServices\nService Details\nEnquiry Form\nAbout\nContact\nSettings";
                features = "Company profile\nService catalogue\nCustomer enquiry form\nCall and email actions\nBusiness hours";
                schema = "Service.id: number\nService.title: text\nService.description: text\nEnquiry.name: text\nEnquiry.phone: text\nEnquiry.message: text";
                rules = "On Enquiry Submit -> validate required fields\nOn Call -> open phone dialer\nOn Email -> open email composer";
            } else if (which == 1) {
                brief = "An education app with courses, lessons, progress tracking and learner profiles.";
                screens = "Home\nCourse Catalogue\nCourse Details\nLesson Player\nMy Progress\nProfile";
                features = "Course categories\nLesson list\nProgress tracking\nBookmarks\nLearner profile";
                schema = "Course.id: number\nCourse.title: text\nLesson.courseId: number\nLesson.title: text\nProgress.lessonId: number\nProgress.completed: boolean";
                rules = "On Lesson Complete -> save progress\nOn Course Select -> open course details\nOn Bookmark -> toggle saved lesson";
            } else if (which == 2) {
                brief = "A media app for browsing and playing video or audio content.";
                screens = "Home\nBrowse\nSearch\nPlayer\nDownloads\nPlaylists\nSettings";
                features = "Media catalogue\nSearch and filters\nPlayback screen\nPlaylists\nDownload history";
                schema = "Media.id: number\nMedia.title: text\nMedia.uri: text\nPlaylist.name: text\nPlaylist.mediaIds: list";
                rules = "On Media Select -> open player\nOn Playlist Add -> save media reference\nOn Download -> check available storage";
            } else if (which == 3) {
                brief = "An online shop app with product catalogue, cart, checkout and order history.";
                screens = "Home\nCategories\nProduct Details\nCart\nCheckout\nOrders\nProfile";
                features = "Product catalogue\nProduct search\nShopping cart\nOrder placement\nOrder history";
                schema = "Product.id: number\nProduct.name: text\nProduct.price: number\nCartItem.productId: number\nCartItem.quantity: number\nOrder.status: text";
                rules = "On Add To Cart -> update cart quantity\nOn Checkout -> validate cart\nOn Order Submit -> create order";
            } else if (which == 4) {
                brief = "A community app with member profiles, posts, comments and notifications.";
                screens = "Feed\nExplore\nCreate Post\nPost Details\nMessages\nNotifications\nProfile";
                features = "Member profiles\nCreate posts\nComments\nLikes\nNotifications";
                schema = "User.id: number\nUser.name: text\nPost.id: number\nPost.authorId: number\nComment.postId: number\nNotification.read: boolean";
                rules = "On Like -> toggle reaction\nOn Comment -> validate and save\nOn Notification Open -> mark as read";
            } else if (which == 5) {
                brief = "A utility app that groups useful tools, preferences and recent activity.";
                screens = "Home\nAll Tools\nTool Details\nHistory\nFavorites\nSettings";
                features = "Tool catalogue\nFavorites\nRecent history\nPreferences\nShare results";
                schema = "Tool.id: number\nTool.name: text\nFavorite.toolId: number\nHistory.toolId: number\nHistory.createdAt: date";
                rules = "On Favorite -> toggle saved tool\nOn Tool Run -> append history\nOn Clear History -> confirm then delete";
            } else {
                brief = "A casual game app with a home screen, gameplay, score tracking and settings.";
                screens = "Game Home\nGameplay\nPause\nResults\nLeaderboard\nSettings";
                features = "Start and pause game\nScore tracking\nBest score\nSound controls\nRestart game";
                schema = "Player.id: number\nPlayer.name: text\nGame.score: number\nGame.bestScore: number\nSettings.soundEnabled: boolean";
                rules = "On Game Start -> reset current score\nOn Game Over -> update best score\nOn Pause -> suspend game loop";
            }
            design.put("Text"); design.put("Button"); design.put("Text input");
            saveData(project, "brief", brief); saveData(project, "screens", screens);
            saveData(project, "features", features); saveData(project, "schema", schema);
            saveData(project, "rules", rules); saveData(project, "design", design.toString());
            toast("Template applied. Customize it in Architect and Designer.");
            openWorkspace(project);
        }).setNegativeButton("Cancel", null).show();
    }

    private void manageScreens(String project) {
        EditText input = editor("One screen name per line", loadData(project, "screens", "Home\nSettings"), 12);
        new AlertDialog.Builder(this).setTitle("Screen Manager").setMessage("Edit the screen list. Keep one screen per line.")
            .setView(input).setNeutralButton("Add screen", (d,w) -> {
                EditText name = editor("New screen name", "", 2);
                new AlertDialog.Builder(this).setTitle("Add screen").setView(name)
                    .setNegativeButton("Cancel", null).setPositiveButton("Add", (x,y) -> {
                        String value = name.getText().toString().trim();
                        if (!value.isEmpty()) {
                            String current = input.getText().toString().trim();
                            input.setText(current.isEmpty() ? value : current + "\n" + value);
                            manageScreensWithText(project, input.getText().toString());
                        }
                    }).show();
            }).setNegativeButton("Cancel", null).setPositiveButton("Save", (d,w) -> {
                manageScreensWithText(project, input.getText().toString());
            }).show();
    }

    private void manageScreensWithText(String project, String value) {
        java.util.LinkedHashSet<String> unique = new java.util.LinkedHashSet<>();
        for (String line : value.split("\\r?\\n")) if (!line.trim().isEmpty()) unique.add(line.trim());
        saveData(project, "screens", android.text.TextUtils.join("\n", unique));
        toast(unique.size() + " screens saved.");
        manageScreens(project);
    }

    private void openDesigner(String project) {
        final String[] components = {"Text", "Button", "Text input", "Image", "Vertical container", "Horizontal container"};
        JSONArray current;
        try { current = new JSONArray(loadData(project, "design", "[]")); }
        catch (JSONException e) { current = new JSONArray(); }
        final JSONArray design = current;
        String[] existing = new String[design.length()];
        for (int i = 0; i < design.length(); i++) existing[i] = design.optString(i);
        LinearLayout panel = vertical();
        panel.setPadding(dp(18), dp(8), dp(18), 0);
        panel.addView(text("SCREEN COMPONENTS", 11, accent, true));
        TextView list = text(existing.length == 0 ? "No components yet." : android.text.TextUtils.join("\n", existing), 14, ink, false);
        list.setPadding(0, dp(8), 0, dp(12));
        panel.addView(list);
        new AlertDialog.Builder(this).setTitle("Visual Designer · Native layout")
            .setItems(components, (d, which) -> {
                design.put(components[which]);
                saveData(project, "design", design.toString());
                openDesigner(project);
            }).setView(panel).setNeutralButton("Clear all", (d, w) -> {
                saveData(project, "design", "[]");
                openDesigner(project);
            }).setNegativeButton("Close", null).show();
    }

    private void openCodeTools(String project) {
        String[] actions = {"Find in source", "Find and replace", "Auto-indent source", "Check braces and quotes"};
        new AlertDialog.Builder(this).setTitle("Code Tools").setItems(actions, (d, which) -> {
            String source = loadData(project, "source", defaultSource(project));
            if (which == 0 || which == 1) {
                LinearLayout form = vertical(); form.setPadding(dp(16), dp(8), dp(16), 0);
                EditText find = editor("Text to find", "", 2); form.addView(find);
                EditText replace = null;
                if (which == 1) { replace = editor("Replace with", "", 2); form.addView(replace); }
                final EditText replacement = replace;
                new AlertDialog.Builder(this).setTitle(which == 0 ? "Find in source" : "Find and replace").setView(form)
                    .setNegativeButton("Cancel", null).setPositiveButton("Run", (x,y) -> {
                        String term = find.getText().toString();
                        if (term.isEmpty()) { toast("Enter text to find."); return; }
                        if (replacement == null) {
                            int count = 0, from = 0;
                            while ((from = source.indexOf(term, from)) >= 0) { count++; from += term.length(); }
                            new AlertDialog.Builder(this).setTitle("Search results").setMessage(count + " match(es) found in MainActivity.java.").setPositiveButton("OK", null).show();
                        } else {
                            String changed = source.replace(term, replacement.getText().toString());
                            saveData(project, "source", changed);
                            toast("Replaced " + ((source.length() - source.replace(term, "").length()) / Math.max(1, term.length())) + " occurrence(s).");
                        }
                    }).show();
            } else if (which == 2) {
                String[] lines = source.split("\\n", -1); StringBuilder formatted = new StringBuilder(); int depth = 0;
                for (String line : lines) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("}") || trimmed.startsWith(");")) depth = Math.max(0, depth - 1);
                    for (int i=0;i<depth;i++) formatted.append("    ");
                    formatted.append(trimmed).append("\n");
                    if (trimmed.endsWith("{")) depth++;
                }
                saveData(project, "source", formatted.toString());
                toast("Basic indentation applied. Review the source before building.");
            } else {
                String result = checkSourceDelimiters(source);
                new AlertDialog.Builder(this).setTitle("Source delimiter check").setMessage(result).setPositiveButton("OK", null).show();
            }
        }).show();
    }

    private String checkSourceDelimiters(String source) {
        java.util.ArrayDeque<Character> stack = new java.util.ArrayDeque<>();
        for (int i=0;i<source.length();i++) {
            char c=source.charAt(i);
            if(c=='{' || c=='(' || c=='[') stack.push(c);
            else if(c=='}' || c==')' || c==']') {
                if(stack.isEmpty()) return "Unexpected closing delimiter at character " + i + ".";
                char open=stack.pop();
                if(!((open=='{'&&c=='}')||(open=='('&&c==')')||(open=='['&&c==']'))) return "Mismatched delimiter at character " + i + ".";
            }
        }
        return stack.isEmpty() ? "✓ Braces, brackets and parentheses are balanced." : "✗ " + stack.size() + " unclosed delimiter(s) remain. Check strings and comments manually.";
    }

    private void inspectGeneratedProject(String project) {
        File root = generatedProjectFolder(project);
        JSONObject metadata = findProject(project);
        String packageName = metadata == null ? "" : metadata.optString("packageName", "");
        String packagePath = packageName.replace('.', '/');
        String[] paths = {"README.md",".gitignore","settings.gradle","build.gradle","gradle.properties","app/build.gradle","app/src/main/AndroidManifest.xml","app/src/main/java/" + packagePath + "/MainActivity.java","app/src/main/res/layout/activity_main.xml","app/src/main/res/values/strings.xml","app/src/main/res/values/styles.xml","factory/dependencies.json","factory/project-plan.json","factory/project-data.json"};
        StringBuilder report = new StringBuilder("Generated project inspection\n\n");
        int found = 0;
        for (String path : paths) {
            File file = new File(root, path);
            boolean ok = file.isFile() && file.length() > 0;
            if (ok) found++;
            report.append(ok ? "✓ " : "✗ ").append(path)
                .append(ok ? "  (" + file.length() + " bytes)" : "  missing").append("\n");
        }
        int checks = 0, passed = 0;
        report.append("\nConfiguration checks\n");
        try {
            String settings = readGeneratedText(root, "settings.gradle");
            boolean ok = settings.contains("include ':app'") || settings.contains("include \":app\"");
            report.append(ok ? "✓ " : "✗ ").append("Gradle includes :app module\n"); checks++; if(ok) passed++;
        } catch (Exception e) { report.append("✗ Gradle settings unreadable\n"); checks++; }
        try {
            String appGradle = readGeneratedText(root, "app/build.gradle");
            boolean ok = appGradle.contains("namespace '" + packageName + "'")
                && appGradle.contains("applicationId '" + packageName + "'")
                && appGradle.contains("compileSdk 35")
                && appGradle.contains("sourceCompatibility JavaVersion.VERSION_17");
            report.append(ok ? "✓ " : "✗ ").append("Application ID / namespace / SDK / Java 17 config\n"); checks++; if(ok) passed++;
        } catch (Exception e) { report.append("✗ App Gradle config unreadable\n"); checks++; }
        try {
            String manifest = readGeneratedText(root, "app/src/main/AndroidManifest.xml");
            boolean ok = manifest.contains("<manifest") && manifest.contains("<application")
                && manifest.contains("android:name=\".MainActivity\"")
                && manifest.contains("android:exported=\"true\"")
                && manifest.contains("android.intent.action.MAIN")
                && manifest.contains("android.intent.category.LAUNCHER");
            report.append(ok ? "✓ " : "✗ ").append("Launcher manifest declarations\n"); checks++; if(ok) passed++;
        } catch (Exception e) { report.append("✗ Manifest unreadable\n"); checks++; }
        try {
            String source = readGeneratedText(root, "app/src/main/java/" + packagePath + "/MainActivity.java");
            boolean ok = packageName.equals(extractJavaPackage(source)) && source.contains("class MainActivity");
            report.append(ok ? "✓ " : "✗ ").append("MainActivity package and class\n"); checks++; if(ok) passed++;
        } catch (Exception e) { report.append("✗ MainActivity source unreadable\n"); checks++; }
        try {
            String layout = readGeneratedText(root, "app/src/main/res/layout/activity_main.xml");
            boolean ok = layout.contains("<LinearLayout") && layout.contains("</LinearLayout>");
            report.append(ok ? "✓ " : "✗ ").append("Layout XML root structure\n"); checks++; if(ok) passed++;
        } catch (Exception e) { report.append("✗ Layout XML unreadable\n"); checks++; }
        try {
            JSONArray dependencies = new JSONArray(readGeneratedText(root, "factory/dependencies.json"));
            new JSONObject(readGeneratedText(root, "factory/project-plan.json"));
            new JSONObject(readGeneratedText(root, "factory/project-data.json"));
            report.append("✓ Project metadata JSON files parse\n"); checks++; passed++;
            int invalid = 0, duplicates = 0;
            java.util.HashSet<String> seen = new java.util.HashSet<>();
            for (int i = 0; i < dependencies.length(); i++) {
                String coordinate = dependencies.optString(i, "");
                if (!isValidMavenCoordinate(coordinate)) invalid++;
                else if (!seen.add(coordinate)) duplicates++;
            }
            boolean dependencyOk = invalid == 0 && duplicates == 0;
            report.append(dependencyOk ? "✓ " : "✗ ").append("Dependency coordinates: ")
                .append(dependencies.length()).append(" total, ").append(invalid).append(" invalid, ")
                .append(duplicates).append(" duplicate\n");
            checks++; if (dependencyOk) passed++;
        } catch (Exception e) { report.append("✗ Project metadata JSON parse failed: ").append(e.getMessage()).append("\n"); checks++; }
        report.append("\nFiles: ").append(found).append("/").append(paths.length)
            .append("  ·  Checks: ").append(passed).append("/").append(checks);
        report.append("\nThis is a static structure/configuration check, not a Gradle build or APK test.");
        new AlertDialog.Builder(this).setTitle("Project Inspector").setMessage(report.toString())
            .setNeutralButton("Generate / refresh", (d,w) -> generateNativeProject(project))
            .setPositiveButton("Close", null).show();
    }

    private String readGeneratedText(File root, String relativePath) throws IOException {
        File file = new File(root, relativePath);
        if (!file.isFile()) throw new IOException("Missing " + relativePath);
        return new String(java.nio.file.Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    private void syncLibraryAssets(String project) {
        File source = new File(libraryRoot(), "assets");
        if (!source.exists() || source.listFiles() == null || source.listFiles().length == 0) {
            toast("Nice Library has no imported assets yet."); return;
        }
        File target = new File(generatedProjectFolder(project), "app/src/main/assets");
        try {
            copyAssetTree(source, target);
            java.util.ArrayList<File> files = new java.util.ArrayList<>();
            collectFiles(target, files);
            toast(files.size() + " asset file(s) synced into this project.");
        } catch (IOException e) { toast("Asset sync failed: " + e.getMessage()); }
    }

    private String defaultSource(String project) {
        JSONObject p=findProject(project);
        String pkg=p==null?"com.example.myapp":p.optString("packageName","com.example.myapp");
        return "package "+pkg+";\n\nimport android.app.Activity;\nimport android.os.Bundle;\n\npublic class MainActivity extends Activity {\n    @Override public void onCreate(Bundle state) {\n        super.onCreate(state);\n        setContentView(R.layout.activity_main);\n    }\n}\n";
    }

    private void openCodeStudio(String project) {
        String saved = loadData(project, "source", defaultSource(project));
        EditText source = editor("MainActivity.java", saved, 18);
        source.setTypeface(Typeface.MONOSPACE);
        LinearLayout box = vertical();
        box.setPadding(dp(16), dp(6), dp(16), 0);
        box.addView(text("MainActivity.java  ·  Java source", 12, accent, true));
        addActionTool(box, "▤  Insert from Nice Library", "Insert a saved Java snippet at the current cursor position.", v -> insertLibrarySnippet(source));
        addActionTool(box, "⌘  Code Studio Tools", "10 quick editing, navigation and diagnostic tools for the current Java source.", v -> showCodeStudioTools(source));
        box.addView(source, new LinearLayout.LayoutParams(-1, dp(390)));
        new AlertDialog.Builder(this).setTitle("Code Studio")
            .setView(box).setNegativeButton("Close", null).setPositiveButton("Save source", (d,w) -> {
                saveData(project, "source", source.getText().toString());
                toast("Java source saved.");
            }).show();
    }

    private void showCodeStudioTools(EditText editor) {
        String[] tools = {"Find next", "Replace all", "Comment / uncomment selection", "Duplicate current line", "Delete current line", "Move current line up", "Move current line down", "Auto-indent", "Remove trailing spaces", "Source diagnostics and statistics"};
        new AlertDialog.Builder(this).setTitle("Code Studio Tools").setItems(tools, (dialog, which) -> {
            if (which == 0) findNextInEditor(editor);
            else if (which == 1) replaceAllInEditor(editor);
            else if (which == 2) toggleCommentSelection(editor);
            else if (which == 3) duplicateEditorLine(editor);
            else if (which == 4) deleteEditorLine(editor);
            else if (which == 5) moveEditorLine(editor, -1);
            else if (which == 6) moveEditorLine(editor, 1);
            else if (which == 7) autoIndentEditor(editor);
            else if (which == 8) trimEditorLines(editor);
            else showEditorDiagnostics(editor);
        }).show();
    }

    private void findNextInEditor(EditText editor) {
        EditText query = editor("Find text", "", 1);
        new AlertDialog.Builder(this).setTitle("Find next").setView(query).setNegativeButton("Cancel", null)
            .setPositiveButton("Find", (d,w) -> {
                String term = query.getText().toString();
                if (term.isEmpty()) { toast("Enter search text."); return; }
                String text = editor.getText().toString();
                int from = Math.max(0, editor.getSelectionEnd());
                int found = text.indexOf(term, from);
                if (found < 0 && from > 0) found = text.indexOf(term);
                if (found < 0) toast("No more matches.");
                else { editor.requestFocus(); editor.setSelection(found, found + term.length()); }
            }).show();
    }

    private void replaceAllInEditor(EditText editor) {
        LinearLayout form = vertical(); form.setPadding(dp(16), dp(8), dp(16), 0);
        EditText find = editor("Find", "", 1), replacement = editor("Replace with", "", 1);
        form.addView(find); form.addView(replacement);
        new AlertDialog.Builder(this).setTitle("Replace all").setView(form).setNegativeButton("Cancel", null)
            .setPositiveButton("Replace", (d,w) -> {
                String term = find.getText().toString();
                if (term.isEmpty()) { toast("Enter text to find."); return; }
                String old = editor.getText().toString();
                int count = 0, at = 0;
                while ((at = old.indexOf(term, at)) >= 0) { count++; at += term.length(); }
                editor.setText(old.replace(term, replacement.getText().toString()));
                toast("Replaced " + count + " occurrence(s).");
            }).show();
    }

    private void toggleCommentSelection(EditText editor) {
        int a = editor.getSelectionStart(), b = editor.getSelectionEnd();
        if (a < 0 || b < 0) return;
        String text = editor.getText().toString();
        int start = text.lastIndexOf("\n", Math.max(0, Math.min(a, text.length()) - 1)) + 1;
        int end = text.indexOf("\n", Math.min(b, text.length()));
        if (end < 0) end = text.length();
        String selected = text.substring(start, end);
        String[] lines = selected.split("\n", -1);
        boolean uncomment = true;
        for (String line : lines) if (!line.trim().isEmpty() && !line.trim().startsWith("//")) { uncomment = false; break; }
        StringBuilder changed = new StringBuilder();
        for (int i=0;i<lines.length;i++) {
            String line = lines[i];
            if (!line.trim().isEmpty()) {
                int indent = line.length() - line.replaceFirst("^\\s+", "").length();
                if (uncomment) {
                    String trimmed = line.substring(indent);
                    if (trimmed.startsWith("//")) line = line.substring(0, indent) + trimmed.substring(2).replaceFirst("^ ", "");
                } else line = line.substring(0, indent) + "// " + line.substring(indent);
            }
            if (i>0) changed.append('\n');
            changed.append(line);
        }
        editor.getText().replace(start, end, changed.toString());
        editor.setSelection(start, start + changed.length());
    }

    private int editorLineStart(String text, int cursor) {
        return text.lastIndexOf("\n", Math.max(0, Math.min(cursor, text.length()) - 1)) + 1;
    }

    private int editorLineEnd(String text, int cursor) {
        int end = text.indexOf("\n", Math.min(cursor, text.length()));
        return end < 0 ? text.length() : end;
    }

    private void duplicateEditorLine(EditText editor) {
        String text = editor.getText().toString(); int cursor = Math.max(0, editor.getSelectionStart());
        int start = editorLineStart(text, cursor), end = editorLineEnd(text, cursor);
        String line = text.substring(start, end);
        String insert = line + "\n";
        editor.getText().insert(end, insert);
        editor.setSelection(Math.min(end + insert.length(), editor.length()));
    }

    private void deleteEditorLine(EditText editor) {
        String text = editor.getText().toString(); int cursor = Math.max(0, editor.getSelectionStart());
        int start = editorLineStart(text, cursor), end = editorLineEnd(text, cursor);
        if (end < text.length()) end++;
        else if (start > 0) start--;
        editor.getText().delete(start, end);
        editor.setSelection(Math.min(start, editor.length()));
    }

    private void moveEditorLine(EditText editor, int direction) {
        String text = editor.getText().toString(); int cursor = Math.max(0, editor.getSelectionStart());
        int start = editorLineStart(text, cursor), end = editorLineEnd(text, cursor);
        if (direction < 0) {
            if (start == 0) { toast("Already on the first line."); return; }
            int prevStart = editorLineStart(text, start - 1);
            String previous = text.substring(prevStart, start - 1);
            String current = text.substring(start, end);
            String changed = text.substring(0, prevStart) + current + "\n" + previous + text.substring(end);
            editor.setText(changed); editor.setSelection(prevStart + Math.min(current.length(), cursor - start));
        } else {
            if (end >= text.length()) { toast("Already on the last line."); return; }
            int nextEnd = editorLineEnd(text, end + 1);
            String current = text.substring(start, end);
            String next = text.substring(end + 1, nextEnd);
            String changed = text.substring(0, start) + next + "\n" + current + text.substring(nextEnd);
            editor.setText(changed); editor.setSelection(start + next.length() + 1 + Math.min(current.length(), cursor - start));
        }
    }

    private void autoIndentEditor(EditText editor) {
        String[] lines = editor.getText().toString().split("\n", -1);
        StringBuilder out = new StringBuilder(); int depth = 0;
        for (int i=0;i<lines.length;i++) {
            String line = lines[i].trim();
            if (line.startsWith("}")) depth = Math.max(0, depth - 1);
            for (int n=0;n<depth;n++) out.append("    ");
            out.append(line);
            if (i < lines.length - 1) out.append('\n');
            if (line.endsWith("{")) depth++;
        }
        editor.setText(out.toString()); toast("Basic indentation applied. Review complex Java blocks.");
    }

    private void trimEditorLines(EditText editor) {
        String[] lines = editor.getText().toString().split("\n", -1);
        StringBuilder out = new StringBuilder();
        for (int i=0;i<lines.length;i++) {
            out.append(lines[i].replaceFirst("\\s+$", ""));
            if (i < lines.length - 1) out.append('\n');
        }
        editor.setText(out.toString()); toast("Trailing spaces removed.");
    }

    private void showEditorDiagnostics(EditText editor) {
        String code = editor.getText().toString();
        int lines = code.isEmpty() ? 0 : code.split("\n", -1).length;
        int chars = code.length(), opens = 0, closes = 0;
        boolean inString = false, escaped = false;
        for (int i=0;i<code.length();i++) {
            char c = code.charAt(i);
            if (inString) { if (escaped) escaped = false; else if (c == '\\') escaped = true; else if (c == '"') inString = false; continue; }
            if (c == '"') inString = true;
            else if (c == '{') opens++;
            else if (c == '}') closes++;
        }
        String result = "Lines: " + lines + "\nCharacters: " + chars + "\nOpening braces: " + opens + "\nClosing braces: " + closes
            + "\nBrace balance: " + (opens == closes ? "balanced" : "possible mismatch")
            + "\nNote: This is a lightweight check, not a Java compiler.";
        new AlertDialog.Builder(this).setTitle("Source diagnostics").setMessage(result).setPositiveButton("OK", null).show();
    }

    private void insertLibrarySnippet(EditText target) {
        JSONArray snippets = readLibraryItems("library_snippets");
        if (snippets.length() == 0) {
            new AlertDialog.Builder(this).setTitle("Code Snippet Library")
                .setMessage("Your snippet library is empty. Add Java snippets in Libraries & Assets first.")
                .setPositiveButton("OK", null).show();
            return;
        }
        String[] entries = new String[snippets.length()];
        for (int i = 0; i < snippets.length(); i++) entries[i] = snippets.optString(i);
        new AlertDialog.Builder(this).setTitle("Insert Java Snippet")
            .setItems(entries, (dialog, index) -> {
                String snippet = entries[index];
                int start = Math.max(0, target.getSelectionStart());
                int end = Math.max(start, target.getSelectionEnd());
                target.getText().replace(start, end, snippet);
                target.setSelection(Math.min(start + snippet.length(), target.length()));
                toast("Snippet inserted at cursor.");
            }).setNegativeButton("Cancel", null).show();
    }

    private void openDataStudio(String project) {
        LinearLayout box = vertical();
        box.setPadding(dp(18), dp(8), dp(18), 0);
        EditText schema = editor("Data fields, one per line. Example:\nUser.name: text\nOrder.total: number", loadData(project, "schema", ""), 7);
        EditText rules = editor("Workflow rules, one per line. Example:\nOn Save -> validate required fields", loadData(project, "rules", ""), 6);
        box.addView(text("DATA SCHEMA", 11, accent, true));        box.addView(schema);
        box.addView(text("WORKFLOW RULES", 11, accent, true));
        box.addView(rules);
        new AlertDialog.Builder(this).setTitle("Data & Logic Studio").setView(box)
            .setNegativeButton("Cancel", null).setPositiveButton("Save", (d,w) -> {
                saveData(project, "schema", schema.getText().toString());
                saveData(project, "rules", rules.getText().toString());
                toast("Data schema and workflow rules saved.");
            }).show();
    }

    private void runProjectChecks(String project) {
        JSONObject p = findProject(project);
        String source = loadData(project, "source", defaultSource(project));
        String brief = loadData(project, "brief", "");
        String pkg = p == null ? "" : p.optString("packageName", "");
        StringBuilder report = new StringBuilder();
        int passed = 0, total = 5;
        if (p != null) { report.append("✓ Project metadata found\\n"); passed++; } else report.append("✗ Project metadata missing\\n");
        if (pkg.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)+")) { report.append("✓ Application ID format valid\\n"); passed++; } else report.append("✗ Application ID invalid\\n");
        if (source.contains("class MainActivity") && source.contains("onCreate")) { report.append("✓ MainActivity structure found\\n"); passed++; } else report.append("✗ MainActivity structure incomplete\\n");
        if (source.contains("package ")) { report.append("✓ Java package declaration found\\n"); passed++; } else report.append("✗ Java package declaration missing\\n");        if (!brief.trim().isEmpty()) { report.append("✓ App brief saved\\n"); passed++; } else report.append("! App brief not written yet\\n");
        report.append("\\nResult: ").append(passed).append("/").append(total).append(" checks passed.\\nThese are source/metadata checks, not a Java compile or APK test.");
        new AlertDialog.Builder(this).setTitle("Test & Repair · Check report").setMessage(report.toString()).setPositiveButton("OK", null).show();
    }


    private void writeProjectFile(File root, String relativePath, String content) throws IOException {
        File target = new File(root, relativePath);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) throw new IOException("Cannot create " + parent);
        try (FileOutputStream out = new FileOutputStream(target)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    private void copyAssetTree(File source,File destination)throws IOException {
        if(!source.exists())return;
        if(source.isDirectory()){
            if(!destination.exists()&&!destination.mkdirs())throw new IOException("Cannot create asset folder");
            File[] children=source.listFiles();if(children!=null)for(File child:children)copyAssetTree(child,new File(destination,child.getName()));
        }else{
            File parent=destination.getParentFile();if(parent!=null)parent.mkdirs();
            try(InputStream in=new FileInputStream(source);FileOutputStream out=new FileOutputStream(destination)){
                byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);
            }
        }
    }

    private void generateNativeProject(String project) {
        JSONObject metadata = findProject(project);
        if (metadata == null) { toast("Project not found."); return; }
        String packageName = metadata.optString("packageName", "com.example.myapp");
        if (!packageName.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)+")) {
            new AlertDialog.Builder(this).setTitle("Project cannot be generated")
                .setMessage("The Application ID is invalid. Open Build Configuration and enter a valid ID such as com.example.myapp.")
                .setPositiveButton("OK", null).show();
            return;
        }
        String packagePath = packageName.replace('.', '/');
        File root = new File(new File(getFilesDir(), "generated-projects"), safePackagePart(project));
        try {
            String source = loadData(project, "source", defaultSource(project));
            String sourcePackage = extractJavaPackage(source);
            if (!packageName.equals(sourcePackage)) {
                new AlertDialog.Builder(this).setTitle("Package mismatch")
                    .setMessage("The saved MainActivity.java package does not match the project's Application ID.\\n\\nProject ID: " + packageName + "\\nSource package: " + (sourcePackage.isEmpty() ? "(missing)" : sourcePackage) + "\\n\\nUpdate the package declaration in Code Studio, or reset the source to the generated default before generating.")
                    .setPositiveButton("OK", null).show();
                return;
            }
            String escapedName = project.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
            writeProjectFile(root, "settings.gradle", "pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }\ndependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { google(); mavenCentral() } }\nrootProject.name = \"" + safePackagePart(project) + "\"\ninclude ':app'\n");
            writeProjectFile(root, "build.gradle", "plugins { id 'com.android.application' version '8.7.3' apply false }\n");
            writeProjectFile(root, "gradle.properties", "org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8\nandroid.useAndroidX=true\n");
            writeProjectFile(root, "README.md", "# " + project.replace("\r", " ").replace("\n", " ") + "\n\n"
                + "Generated Android Gradle project by Nice App Factory.\n\n"
                + "## Build prerequisites\n- JDK 17\n- Gradle 8.9 or newer\n- Android SDK Platform 35 and Android Build Tools\n\n"
                + "## Build a debug APK\nRun `gradle assembleDebug` from this folder. The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.\n\n"
                + "This export contains source files only; it does not bundle a Gradle wrapper, JDK, Android SDK, or release signing key. Configure a secure release signing setup separately before publishing.\n");
            writeProjectFile(root, ".gitignore", ".gradle/\n**/build/\nlocal.properties\n.idea/\n*.iml\n*.jks\n*.keystore\n");
            writeProjectFile(root, "app/build.gradle", appGradleFor(project, packageName));
            StringBuilder permissionXml=new StringBuilder();
            for(String permission:loadData(project,"permissions","").split("\\n"))
                if(permission.trim().matches("android\\.permission\\.[A-Z0-9_]+")) permissionXml.append("<uses-permission android:name=\"").append(permission.trim()).append("\"/>");
            writeProjectFile(root, "app/src/main/AndroidManifest.xml", "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">"+permissionXml+"<application android:label=\""+escapedName+"\" android:theme=\"@android:style/Theme.Material.Light.NoActionBar\"><activity android:name=\".MainActivity\" android:exported=\"true\"><intent-filter><action android:name=\"android.intent.action.MAIN\"/><category android:name=\"android.intent.category.LAUNCHER\"/></intent-filter></activity></application></manifest>\n");
            writeProjectFile(root, "app/src/main/java/" + packagePath + "/MainActivity.java", source);
            writeProjectFile(root, "app/src/main/res/layout/activity_main.xml", buildLayoutXml(project));
            writeProjectFile(root, "app/src/main/res/values/strings.xml", "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources><string name=\"app_name\">" + escapedName + "</string></resources>\n");
            writeProjectFile(root, "app/src/main/res/values/styles.xml", "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources><style name=\"AppTheme\" parent=\"android:style/Theme.Material.Light.NoActionBar\" /></resources>\n");
            writeProjectFile(root, "factory/dependencies.json", loadData(project, "dependencies", "[]"));
            writeProjectFile(root, "factory/project-data.json", buildProjectDataSnapshot(project, metadata).toString(2));
            copyAssetTree(new File(libraryRoot(), "assets"), new File(root, "app/src/main/assets"));
            writeProjectFile(root, "factory/project-plan.json", new JSONObject()
                .put("name", project).put("packageName", packageName)
                .put("category", metadata.optString("appType", "Other"))
                .put("brief", loadData(project, "brief", ""))
                .put("screens", loadData(project, "screens", ""))
                .put("features", loadData(project, "features", ""))
                .put("components", loadData(project, "design", "[]"))
                .put("dataSchema", loadData(project, "schema", ""))
                .put("workflowRules", loadData(project, "rules", "")).toString(2));
            new AlertDialog.Builder(this).setTitle("Native project generated")
                .setMessage("Project files were written successfully to the app's private storage:\n\n" + root.getAbsolutePath() + "\n\nThis creates the source project structure only. It does not compile an APK.")
                .setPositiveButton("OK", null).show();
        } catch (Exception e) {
            new AlertDialog.Builder(this).setTitle("Generation failed").setMessage(e.getMessage()).setPositiveButton("OK", null).show();
        }
    }



    private String extractJavaPackage(String source) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern
            .compile("(?m)^\\s*package\\s+([A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)*)\\s*;")
            .matcher(source == null ? "" : source);
        return matcher.find() ? matcher.group(1) : "";
    }

    private JSONObject buildProjectDataSnapshot(String project, JSONObject metadata) throws JSONException {
        JSONObject snapshot = new JSONObject();
        snapshot.put("formatVersion", 1);
        snapshot.put("project", new JSONObject(metadata.toString()));
        JSONObject data = new JSONObject();
        String[] fields = {"brief", "screens", "features", "source", "design", "schema", "rules", "dependencies", "versionName", "versionCode", "minSdk", "targetSdk", "permissions"};
        for (String field : fields) data.put(field, loadData(project, field, field.equals("design") || field.equals("dependencies") ? "[]" : ""));
        snapshot.put("data", data);
        return snapshot;
    }

    private void restoreProjectDataSnapshot(File root, String project) throws Exception {
        File file = new File(root, "factory/project-data.json");
        if (!file.isFile()) return;
        JSONObject snapshot = new JSONObject(new String(java.nio.file.Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        JSONObject data = snapshot.optJSONObject("data");
        if (data != null) {
            JSONArray names = data.names();
            if (names != null) for (int i = 0; i < names.length(); i++) {
                String key = names.optString(i);
                saveData(project, key, data.optString(key, ""));
            }
        }
        JSONObject imported = snapshot.optJSONObject("project");
        if (imported != null) {
            JSONArray projects = readProjects();
            boolean found = false;
            for (int i = 0; i < projects.length(); i++) {
                JSONObject item = projects.optJSONObject(i);
                if (item != null && project.equals(item.optString("name"))) {
                    item.put("packageName", imported.optString("packageName", "com.example." + safePackagePart(project)));
                    item.put("appType", imported.optString("appType", "Other"));
                    found = true;
                    break;
                }
            }
            if (!found) {
                JSONObject item = new JSONObject(imported.toString());
                item.put("name", project);
                item.put("packageName", "com.example." + safePackagePart(project));
                projects.put(item);
            }
            preferences.edit().putString(PROJECTS, projects.toString()).apply();
        }
    }

    private String xmlEscape(String v) {
        return v.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&apos;");
    }
    private String buildLayoutXml(String project) {
        JSONArray a;
        try { a = new JSONArray(loadData(project,"design","[]")); } catch (JSONException e) { a = new JSONArray(); }
        StringBuilder x = new StringBuilder("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        x.append("<LinearLayout xmlns:android=\"http://schemas.android.com/apk/res/android\" android:layout_width=\"match_parent\" android:layout_height=\"match_parent\" android:orientation=\"vertical\" android:padding=\"20dp\">\n");
        if (a.length()==0) a.put("Text");
        for(int i=0;i<a.length();i++) {
            String c=a.optString(i,"Text");
            if(c.equals("Text")) x.append("<TextView android:layout_width=\"match_parent\" android:layout_height=\"wrap_content\" android:text=\"").append(xmlEscape(project)).append("\" android:textSize=\"24sp\" android:padding=\"8dp\" />\n");
            else if(c.equals("Button")) x.append("<Button android:layout_width=\"match_parent\" android:layout_height=\"wrap_content\" android:text=\"Continue\" />\n");
            else if(c.equals("Text input")) x.append("<EditText android:layout_width=\"match_parent\" android:layout_height=\"wrap_content\" android:hint=\"Enter text\" />\n");
            else if(c.equals("Image")) x.append("<ImageView android:layout_width=\"match_parent\" android:layout_height=\"160dp\" android:contentDescription=\"Image\" android:scaleType=\"centerCrop\" />\n");
            else if(c.equals("Vertical container")) x.append("<LinearLayout android:layout_width=\"match_parent\" android:layout_height=\"wrap_content\" android:orientation=\"vertical\" />\n");
            else if(c.equals("Horizontal container")) x.append("<LinearLayout android:layout_width=\"match_parent\" android:layout_height=\"wrap_content\" android:orientation=\"horizontal\" />\n");
        }
        return x.append("</LinearLayout>\n").toString();
    }
    private boolean isValidMavenCoordinate(String value) {
        return value != null && value.matches("[A-Za-z0-9_][A-Za-z0-9_.-]*:[A-Za-z0-9_][A-Za-z0-9_.-]*:[A-Za-z0-9_][A-Za-z0-9_.+-]*");
    }

    private boolean hasDependency(JSONArray dependencies, String coordinate) {
        if (dependencies == null || coordinate == null) return false;
        for (int i = 0; i < dependencies.length(); i++) {
            if (coordinate.equals(dependencies.optString(i, ""))) return true;
        }
        return false;
    }

    private String appGradleFor(String project,String pkg) {
        String versionName=loadData(project,"versionName","1.0.0").trim();
        versionName=versionName.replaceAll("[^A-Za-z0-9._+-]", "");
        if(versionName.length()>32) versionName=versionName.substring(0,32);
        if(versionName.isEmpty()) versionName="1.0.0";
        int versionCode=parseBoundedInt(loadData(project,"versionCode","1"),1,1,2000000000);
        int minSdk=parseBoundedInt(loadData(project,"minSdk","26"),26,21,35);
        int targetSdk=parseBoundedInt(loadData(project,"targetSdk","35"),35,minSdk,35);
        StringBuilder g=new StringBuilder("plugins { id 'com.android.application' }\nandroid {\n    namespace '"+pkg+"'\n    compileSdk 35\n    defaultConfig { applicationId '"+pkg+"'; minSdk "+minSdk+"; targetSdk "+targetSdk+"; versionCode "+versionCode+"; versionName '"+versionName+"' }\n    compileOptions { sourceCompatibility JavaVersion.VERSION_17; targetCompatibility JavaVersion.VERSION_17 }\n}\n");
        JSONArray a;
        try { a=new JSONArray(loadData(project,"dependencies","[]")); } catch(JSONException e){a=new JSONArray();}
        if(a.length()>0) {
            g.append("dependencies {\n");
            for(int i=0;i<a.length();i++){String c=a.optString(i,"");if(isValidMavenCoordinate(c))g.append("    implementation '").append(c).append("'\n");}
            g.append("}\n");
        }
        return g.toString();
    }
    private void openDependencyLibrary(String project) {
        final String[] items={"androidx.appcompat:appcompat:1.7.0","androidx.recyclerview:recyclerview:1.3.2","androidx.constraintlayout:constraintlayout:2.2.0","androidx.core:core:1.15.0","com.google.android.material:material:1.12.0","androidx.lifecycle:lifecycle-viewmodel:2.8.7","androidx.room:room-runtime:2.6.1","com.squareup.retrofit2:retrofit:2.11.0","com.squareup.okhttp3:okhttp:4.12.0","com.google.code.gson:gson:2.11.0"};
        JSONArray saved;
        try{saved=new JSONArray(loadData(project,"dependencies","[]"));}catch(JSONException e){saved=new JSONArray();}
        String[] labels=new String[items.length];
        for(int i=0;i<items.length;i++)labels[i]=(hasDependency(saved,items[i])?"✓  ":"+  ")+items[i];
        new AlertDialog.Builder(this).setTitle("Dependency Library · Add / remove").setItems(labels,(d,w)->{
            JSONArray a;try{a=new JSONArray(loadData(project,"dependencies","[]"));}catch(JSONException e){a=new JSONArray();}
            boolean removed=false;for(int i=0;i<a.length();i++)if(items[w].equals(a.optString(i))){a.remove(i);removed=true;break;}
            if(!removed)a.put(items[w]);saveData(project,"dependencies",a.toString());openDependencyLibrary(project);
        }).setNeutralButton("Add custom",(d,w)->{
            EditText e=editor("group:artifact:version","",2);
            new AlertDialog.Builder(this).setTitle("Custom Maven dependency").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Add",(x,y)->{
                String v=e.getText().toString().trim();if(!isValidMavenCoordinate(v)){toast("Invalid Maven coordinate.");return;}
                JSONArray a;try{a=new JSONArray(loadData(project,"dependencies","[]"));}catch(JSONException z){a=new JSONArray();}
                if(!hasDependency(a,v))a.put(v);saveData(project,"dependencies",a.toString());openDependencyLibrary(project);
            }).show();
        }).setPositiveButton("Done",null).show();
    }
    private void previewLayoutXml(String project) {
        EditText e=editor("activity_main.xml",buildLayoutXml(project),18);e.setTypeface(Typeface.MONOSPACE);e.setEnabled(false);
        new AlertDialog.Builder(this).setTitle("Native Android Layout XML").setView(e).setNeutralButton("Save",(d,w)->{
            File root=new File(new File(getFilesDir(),"generated-projects"),safePackagePart(project));
            try{writeProjectFile(root,"app/src/main/res/layout/activity_main.xml",buildLayoutXml(project));toast("XML layout saved.");}catch(IOException ex){toast(ex.getMessage());}
        }).setPositiveButton("Close",null).show();
    }


    private String pendingZipProject="";
    private void exportProjectZip(String project) {
        File root=new File(new File(getFilesDir(),"generated-projects"),safePackagePart(project));
        if(!root.exists()){generateNativeProject(project);toast("Generate the project first, then export it.");return;}
        pendingZipProject=project;
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/zip");
        i.putExtra(Intent.EXTRA_TITLE,safePackagePart(project)+"-project.zip");startActivityForResult(i,7102);
    }
    private void importProjectZip(String project) {
        pendingZipProject=project;
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/zip");startActivityForResult(i,7103);
    }
    private void zipTree(File base,File node,ZipOutputStream zip)throws IOException {
        File[] children=node.listFiles();if(children==null)return;
        for(File child:children){
            if(child.isDirectory()){zipTree(base,child,zip);continue;}
            String name=base.toURI().relativize(child.toURI()).getPath();zip.putNextEntry(new ZipEntry(name));
            try(InputStream in=new FileInputStream(child)){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)zip.write(b,0,n);}
            zip.closeEntry();        }
    }
    private void unzipProject(Uri uri,String project)throws IOException {
        File root=new File(new File(getFilesDir(),"generated-projects"),safePackagePart(project));if(!root.exists()&&!root.mkdirs())throw new IOException("Cannot create project directory");
        try(InputStream in=getContentResolver().openInputStream(uri)){
            if(in==null)throw new IOException("Cannot read selected ZIP");
            try(ZipInputStream zip=new ZipInputStream(in)){
                ZipEntry entry;byte[] b=new byte[8192];String base=root.getCanonicalPath()+File.separator;
                while((entry=zip.getNextEntry())!=null){
                    File target=new File(root,entry.getName());
                    if(!target.getCanonicalPath().startsWith(base))throw new IOException("Unsafe ZIP path blocked");
                    if(entry.isDirectory())target.mkdirs();else{
                        File parent=target.getParentFile();if(parent!=null)parent.mkdirs();
                        try(FileOutputStream out=new FileOutputStream(target)){int n;while((n=zip.read(b))!=-1)out.write(b,0,n);}
                    }
                    zip.closeEntry();
                }
            }
        }
        try { restoreProjectDataSnapshot(root, project); }
        catch (Exception e) { throw new IOException("Project data restore failed: " + e.getMessage(), e); }    }

    private File libraryRoot() {
        File root = new File(getFilesDir(), "nice-library");
        if (!root.exists()) root.mkdirs();
        return root;
    }

    private JSONArray readLibraryItems(String key) {
        try { return new JSONArray(preferences.getString(key, "[]")); }
        catch (JSONException e) { return new JSONArray(); }
    }

    private void openLibraries() {
        LinearLayout panel = vertical();
        panel.setPadding(dp(18), dp(8), dp(18), dp(4));
        addActionTool(panel, "⬇  Install Expanded Starter Pack", "Merge bundled UI components into Nice Library without removing your entries.", v -> installExpandedLibraryPack());
        addActionTool(panel, "{ }  Install Java Snippet Pack", "Add reusable Java examples to Code Studio without deleting your snippets.", v -> installBundledSnippets());
        addActionTool(panel, "▦  Browse App Templates", "Apply a starter plan to the active project.", v -> { if (activeProjectName == null || activeProjectName.trim().isEmpty()) toast("Open a project first."); else applyProjectTemplate(activeProjectName); });
        addActionTool(panel, "▦  Component Library", "Save and reuse common native UI patterns.", v -> openComponentLibrary());
        addActionTool(panel, "{ }  Code Snippet Library", "Store reusable Java code snippets.", v -> openSnippetLibrary());
        addActionTool(panel, "▧  Asset Library", "Import images, fonts, audio and other project resources.", v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, 7101);
        });
        addActionTool(panel, "▤  View Imported Assets", "Browse files stored in the shared app library.", v -> showDirectoryContents(new File(libraryRoot(), "assets"), "Asset Library"));
        new AlertDialog.Builder(this).setTitle("Nice Library").setView(panel)
            .setNegativeButton("Close", null).show();
    }

    private String readBundledText(String assetPath) throws IOException {
        try (InputStream in = getAssets().open(assetPath); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192]; int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            return out.toString("UTF-8");
        }
    }
    private void installExpandedLibraryPack() {
        try {
            JSONArray bundled = new JSONArray(readBundledText("factory/catalogs/components.json"));
            JSONArray existing = readLibraryItems("library_components");
            java.util.LinkedHashSet<String> merged = new java.util.LinkedHashSet<>();
            for (int i=0;i<existing.length();i++) merged.add(existing.optString(i));
            int before = merged.size();
            for (int i=0;i<bundled.length();i++) { String entry=bundled.optString(i,"").trim(); if(!entry.isEmpty()) merged.add(entry); }
            JSONArray result = new JSONArray(); for(String entry:merged) result.put(entry);
            preferences.edit().putString("library_components",result.toString()).apply();
            toast((merged.size()-before)+" new components added; "+merged.size()+" available.");
            showLibraryEditor("Component Library","library_components","Component name / layout description");
        } catch(Exception e) { toast("Starter pack could not be loaded: "+e.getMessage()); }
    }
    private void openComponentLibrary() {
        JSONArray items = readLibraryItems("library_components");
        if (items.length() == 0) {
            String[] starter = {"Login screen layout", "Profile card", "Settings row", "Primary action button", "List item"};
            for (String s : starter) items.put(s);
        }
        try {
            JSONArray bundled=new JSONArray(readBundledText("factory/catalogs/components.json"));
            java.util.LinkedHashSet<String> merged=new java.util.LinkedHashSet<>();
            for(int i=0;i<items.length();i++) merged.add(items.optString(i));
            for(int i=0;i<bundled.length();i++) merged.add(bundled.optString(i));
            items=new JSONArray(); for(String entry:merged) items.put(entry);
        } catch(Exception ignored) { }
        preferences.edit().putString("library_components",items.toString()).apply();
        showLibraryEditor("Component Library","library_components","Component name / layout description");
    }

    private void installBundledSnippets() {
        try {
            JSONArray bundled = new JSONArray(readBundledText("factory/catalogs/snippets.json"));
            JSONArray existing = readLibraryItems("library_snippets");
            java.util.LinkedHashSet<String> merged = new java.util.LinkedHashSet<>();
            for (int i=0;i<existing.length();i++) merged.add(existing.optString(i));
            int before = merged.size();
            for (int i=0;i<bundled.length();i++) {
                JSONObject item=bundled.optJSONObject(i); if(item==null) continue;
                String title=item.optString("title","Java snippet").trim();
                String language=item.optString("language","java").trim();
                String code=item.optString("code","").trim();
                if(!code.isEmpty()) merged.add("// "+title+" ["+language+"]\\n"+code);
            }
            JSONArray result=new JSONArray(); for(String entry:merged) result.put(entry);
            preferences.edit().putString("library_snippets",result.toString()).apply();
            toast((merged.size()-before)+" new snippets added; "+merged.size()+" available.");
            showLibraryEditor("Code Snippet Library","library_snippets","Snippet name and Java code");
        } catch(Exception e) { toast("Snippet pack could not be loaded: "+e.getMessage()); }
    }

    private void openSnippetLibrary() {
        showLibraryEditor("Code Snippet Library", "library_snippets", "Snippet name and Java code");
    }

    private void showLibraryEditor(String title, String key, String hint) {
        JSONArray items=readLibraryItems(key);
        String[] entries=new String[items.length()];
        for(int i=0;i<items.length();i++)entries[i]=items.optString(i);
        new AlertDialog.Builder(this).setTitle(title)
            .setItems(entries,(dialog,index)->{
                String selected=entries[index];
                String[] actions=key.equals("library_components")
                    ? new String[]{"Use in current project","Edit entry","Delete entry"}
                    : new String[]{"Edit entry","Delete entry"};
                new AlertDialog.Builder(this).setTitle(selected).setItems(actions,(d,which)->{
                    if(key.equals("library_components") && which==0){
                        JSONArray design;try{design=new JSONArray(loadData(activeProjectName,"design","[]"));}catch(JSONException e){design=new JSONArray();}
                        String lower=selected.toLowerCase();
                        if(lower.contains("login")){design.put("Text");design.put("Text input");design.put("Button");}
                        else if(lower.contains("button"))design.put("Button");
                        else if(lower.contains("settings")||lower.contains("profile")||lower.contains("list"))design.put("Text");
                        else design.put("Text");
                        saveData(activeProjectName,"design",design.toString());
                        toast("Library component added to Visual Designer.");
                    } else {
                        int actionIndex=key.equals("library_components")?which-1:which;
                        if(actionIndex==0) editLibraryEntry(title,key,hint,index,selected);
                        else {
                            JSONArray next=readLibraryItems(key);next.remove(index);
                            preferences.edit().putString(key,next.toString()).apply();
                            toast("Library entry deleted.");
                            showLibraryEditor(title,key,hint);
                        }
                    }
                }).show();
            })
            .setNeutralButton("Add new",(d,w)->addLibraryEntry(title,key,hint))
            .setPositiveButton("Done",null).show();
    }

    private void editLibraryEntry(String title,String key,String hint,int index,String oldValue) {
        EditText input=editor(hint,oldValue,5);
        new AlertDialog.Builder(this).setTitle("Edit library entry").setView(input)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
                String value=input.getText().toString().trim();if(value.isEmpty())return;
                JSONArray original=readLibraryItems(key);JSONArray items=new JSONArray();
                for(int i=0;i<original.length();i++)items.put(i==index?value:original.opt(i));
                preferences.edit().putString(key,items.toString()).apply();
                toast("Library entry updated.");showLibraryEditor(title,key,hint);
            }).show();
    }

    private void addLibraryEntry(String title, String key, String hint) {
        LinearLayout form = vertical();
        form.setPadding(dp(16), dp(6), dp(16), 0);
        EditText entry = editor(hint, "", 5);
        form.addView(entry);
        new AlertDialog.Builder(this).setTitle("Add to " + title).setView(form)
            .setNegativeButton("Cancel", null).setPositiveButton("Save", (d,w) -> {
                String value = entry.getText().toString().trim();
                if (value.isEmpty()) return;
                JSONArray items = readLibraryItems(key);
                items.put(value);
                preferences.edit().putString(key, items.toString()).apply();
                toast("Saved to " + title + ".");
                showLibraryEditor(title, key, hint);
            }).show();
    }

    private void openProjectFiles(String project) {
        File root = generatedProjectFolder(project);
        if (!root.exists()) {
            new AlertDialog.Builder(this).setTitle("Project files")
                .setMessage("No generated source folder exists yet. Run Generate Native Project first.")
                .setPositiveButton("Generate now", (d,w) -> generateNativeProject(project))
                .setNegativeButton("Close", null).show();
            return;
        }
        showProjectFileManager(root, project, "");
    }

    private boolean isInsideProjectRoot(File root, File target) {
        try {
            String base = root.getCanonicalPath();
            String path = target.getCanonicalPath();
            return path.equals(base) || path.startsWith(base + File.separator);
        } catch (IOException e) { return false; }
    }

    private boolean validChildName(String name) {
        return name != null && !name.trim().isEmpty()
            && !name.equals(".") && !name.equals("..")
            && !name.contains("/") && !name.contains("\\")
            && !name.matches(".*[<>:\"|?*].*");
    }

    private void showProjectFileManager(File root, String project, String filter) {
        if (!root.exists() || !root.isDirectory() || !isInsideProjectRoot(root, root)) {
            toast("Project folder is unavailable."); return;
        }
        java.util.ArrayList<File> all = new java.util.ArrayList<>();
        collectFiles(root, all);
        final String query = filter == null ? "" : filter.trim().toLowerCase(java.util.Locale.ROOT);
        java.util.ArrayList<File> visible = new java.util.ArrayList<>();
        for (File file : all) {
            String relative = root.toURI().relativize(file.toURI()).getPath();
            if (query.isEmpty() || relative.toLowerCase(java.util.Locale.ROOT).contains(query)) visible.add(file);
        }
        String[] labels = new String[visible.size()];
        for (int i=0;i<visible.size();i++) {
            File file = visible.get(i);
            String relative = root.toURI().relativize(file.toURI()).getPath();
            labels[i] = relative + "   ·   " + formatFileSize(file.length());
        }
        String heading = project + " · Project Files" + (query.isEmpty() ? "" : " · Search: " + filter);
        String[] actions = {"＋ New file", "▣ New folder", "⌕ Search files", "↻ Refresh"};
        new AlertDialog.Builder(this).setTitle(heading)
            .setItems(labels, (d,which) -> showProjectFileActions(root, project, visible.get(which)))
            .setNeutralButton("Manage", (d,w) -> new AlertDialog.Builder(this).setTitle("Project file tools")
                .setItems(actions, (x,which) -> {
                    if (which == 0) createProjectFile(root, project);
                    else if (which == 1) createProjectFolder(root, project);
                    else if (which == 2) searchProjectFiles(root, project);
                    else showProjectFileManager(root, project, "");
                }).show())
            .setNegativeButton("Close", null)
            .setOnCancelListener(d -> { })
            .show();
        if (visible.isEmpty()) {
            new AlertDialog.Builder(this).setTitle("No matching files")
                .setMessage(query.isEmpty() ? "This project folder has no files yet." : "No files match your search.")
                .setPositiveButton("File tools", (d,w) -> new AlertDialog.Builder(this).setTitle("Project file tools")
                    .setItems(actions, (x,which) -> {
                        if (which == 0) createProjectFile(root, project);
                        else if (which == 1) createProjectFolder(root, project);
                        else if (which == 2) searchProjectFiles(root, project);
                        else showProjectFileManager(root, project, "");
                    }).show())
                .setNegativeButton("Close", null).show();
        }
    }

    private void showDirectoryContents(File directory, String title) {
        if (directory == null) { toast("Folder is unavailable."); return; }
        if (!directory.exists() && !directory.mkdirs()) { toast("Could not open folder."); return; }
        if (!directory.isDirectory()) { toast("Selected path is not a folder."); return; }
        java.util.ArrayList<File> files = new java.util.ArrayList<>();
        collectFiles(directory, files);
        java.util.ArrayList<File> safeFiles = new java.util.ArrayList<>();
        for (File file : files) {
            try {
                String base = directory.getCanonicalPath() + File.separator;
                if (file.getCanonicalPath().startsWith(base) && file.isFile()) safeFiles.add(file);
            } catch (IOException ignored) { }
        }
        if (safeFiles.isEmpty()) {
            new AlertDialog.Builder(this).setTitle(title)
                .setMessage("No imported files yet. Use Asset Library to import images, fonts, audio or other resources.")
                .setPositiveButton("OK", null).show();
            return;
        }
        String[] labels = new String[safeFiles.size()];
        for (int i = 0; i < safeFiles.size(); i++) {
            File file = safeFiles.get(i);
            String relative = directory.toURI().relativize(file.toURI()).getPath();
            labels[i] = relative + "  ·  " + formatFileSize(file.length());
        }
        new AlertDialog.Builder(this).setTitle(title + " · " + safeFiles.size() + " files")
            .setItems(labels, (dialog, which) -> {
                File selected = safeFiles.get(which);
                String info = "Name: " + selected.getName()
                    + "\\nSize: " + formatFileSize(selected.length())
                    + "\\nPath: " + selected.getAbsolutePath()
                    + "\\nType: " + (isEditableProjectText(selected) ? "Text file" : "Binary / media file");
                new AlertDialog.Builder(this).setTitle(selected.getName()).setMessage(info)
                    .setPositiveButton("OK", null).show();
            })
            .setNegativeButton("Close", null).show();
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(java.util.Locale.ROOT, "%.1f KB", bytes / 1024.0);
        return String.format(java.util.Locale.ROOT, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private void searchProjectFiles(File root, String project) {
        EditText input = editor("File name or path contains…", "", 1);
        new AlertDialog.Builder(this).setTitle("Search project files").setView(input)
            .setNegativeButton("Cancel", null).setPositiveButton("Search", (d,w) ->
                showProjectFileManager(root, project, input.getText().toString())).show();
    }

    private void showProjectFileActions(File root, String project, File file) {
        if (!isInsideProjectRoot(root, file) || !file.isFile()) { toast("Invalid project file."); return; }
        String[] actions = {"Edit / Open", "Rename", "Duplicate", "Delete", "File details"};
        new AlertDialog.Builder(this).setTitle(file.getName()).setItems(actions, (d,which) -> {
            if (which == 0) editProjectFile(root, project, file);
            else if (which == 1) renameProjectFile(root, project, file);
            else if (which == 2) duplicateProjectFile(root, project, file);
            else if (which == 3) deleteProjectFile(root, project, file);
            else showProjectFileDetails(root, file);
        }).show();
    }

    private void createProjectFile(File root, String project) {
        EditText input = editor("Example: app/src/main/java/Example.java", "", 2);
        new AlertDialog.Builder(this).setTitle("Create project file").setMessage("Use a relative path. Missing folders are created automatically.")
            .setView(input).setNegativeButton("Cancel", null).setPositiveButton("Create", (d,w) -> {
                String relative = input.getText().toString().trim();
                if (relative.isEmpty() || relative.startsWith("/") || relative.contains("\\") || relative.contains("..")) {
                    toast("Enter a safe relative file path."); return;
                }
                File target = new File(root, relative);
                if (!isInsideProjectRoot(root, target) || target.equals(root)) { toast("Path is outside the project."); return; }
                try {
                    File parent = target.getParentFile();
                    if (parent != null && !parent.exists() && !parent.mkdirs()) throw new IOException("Could not create folders");
                    if (!target.createNewFile()) { toast("A file with this name already exists."); return; }
                    toast("File created."); editProjectFile(root, project, target);
                } catch (Exception e) { toast("Create failed: " + e.getMessage()); }
            }).show();
    }

    private void createProjectFolder(File root, String project) {
        EditText input = editor("Example: app/src/main/res/drawable", "", 1);
        new AlertDialog.Builder(this).setTitle("Create project folder").setView(input)
            .setNegativeButton("Cancel", null).setPositiveButton("Create", (d,w) -> {
                String relative = input.getText().toString().trim();
                if (relative.isEmpty() || relative.startsWith("/") || relative.contains("\\") || relative.contains("..")) {
                    toast("Enter a safe relative folder path."); return;
                }
                File folder = new File(root, relative);
                if (!isInsideProjectRoot(root, folder) || folder.equals(root)) { toast("Path is outside the project."); return; }
                if (folder.exists()) { toast("That path already exists."); return; }
                if (folder.mkdirs()) { toast("Folder created."); showProjectFileManager(root, project, ""); }
                else toast("Could not create folder.");
            }).show();
    }

    private boolean isEditableProjectText(File file) {
        String n = file.getName().toLowerCase(java.util.Locale.ROOT);
        String[] extensions = {".java",".kt",".xml",".gradle",".kts",".json",".txt",".md",".html",".htm",".css",".js",".properties",".pro",".yml",".yaml",".sql",".csv",".sh",".bat",".toml",".gitignore"};
        if (n.equals("dockerfile") || n.equals("makefile")) return true;
        for (String ext : extensions) if (n.endsWith(ext)) return true;
        return false;
    }

    private void editProjectFile(File root, String project, File file) {
        try {
            if (!isInsideProjectRoot(root, file) || !file.isFile()) throw new IOException("Invalid file path");
            if (!isEditableProjectText(file)) {
                new AlertDialog.Builder(this).setTitle("Binary / unsupported file")
                    .setMessage("This file type is protected from text editing. You can still rename, duplicate or delete it.")
                    .setPositiveButton("OK", null).show(); return;
            }
            if (file.length() > 2L * 1024L * 1024L) {
                toast("Files larger than 2 MB are not opened in the text editor."); return;
            }
            String body = new String(java.nio.file.Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            EditText input = editor("Edit " + file.getName(), body, 18);
            input.setTypeface(Typeface.MONOSPACE);
            input.setTextSize(13);
            input.setEnabled(true);
            input.setSingleLine(false);
            new AlertDialog.Builder(this).setTitle("Editor · " + file.getName()).setView(input)
                .setNegativeButton("Cancel", null).setNeutralButton("Save", (d,w) -> {
                    try {
                        if (!isInsideProjectRoot(root, file) || !file.isFile()) throw new IOException("File changed or moved");
                        File temp = new File(file.getParentFile(), file.getName() + ".nice-tmp");
                        try (FileOutputStream out = new FileOutputStream(temp)) {
                            out.write(input.getText().toString().getBytes(StandardCharsets.UTF_8));
                            out.flush();
                            out.getFD().sync();
                        }
                        if (file.exists() && !file.delete()) { temp.delete(); throw new IOException("Could not replace original file"); }
                        if (!temp.renameTo(file)) { temp.delete(); throw new IOException("Could not save updated file"); }
                        toast("File saved successfully.");
                    } catch (Exception e) { toast("Save failed: " + e.getMessage()); }
                }).show();
        } catch (Exception e) { toast("Could not open file: " + e.getMessage()); }
    }

    private void renameProjectFile(File root, String project, File file) {
        EditText input = editor("New file name", file.getName(), 1);
        new AlertDialog.Builder(this).setTitle("Rename file").setView(input)
            .setNegativeButton("Cancel", null).setPositiveButton("Rename", (d,w) -> {
                String name = input.getText().toString().trim();
                if (!validChildName(name)) { toast("Enter a valid file name without folders."); return; }
                File target = new File(file.getParentFile(), name);
                if (!isInsideProjectRoot(root, target) || target.exists()) { toast("Target exists or is outside the project."); return; }
                if (file.renameTo(target)) { toast("File renamed."); showProjectFileManager(root, project, ""); }
                else toast("Rename failed.");
            }).show();
    }

    private void duplicateProjectFile(File root, String project, File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        String copyName = dot > 0 ? name.substring(0,dot) + "_copy" + name.substring(dot) : name + "_copy";
        File target = new File(file.getParentFile(), copyName);
        int suffix = 2;
        while (target.exists() && suffix < 1000) {
            String candidate = dot > 0 ? name.substring(0,dot) + "_copy" + suffix + name.substring(dot) : name + "_copy" + suffix;
            target = new File(file.getParentFile(), candidate); suffix++;
        }
        if (!isInsideProjectRoot(root, target)) { toast("Invalid target path."); return; }
        try (InputStream in = new FileInputStream(file); FileOutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[8192]; int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            toast("File duplicated."); showProjectFileManager(root, project, "");
        } catch (Exception e) { toast("Duplicate failed: " + e.getMessage()); }
    }

    private void deleteProjectFile(File root, String project, File file) {
        new AlertDialog.Builder(this).setTitle("Delete file?")
            .setMessage("This permanently deletes " + file.getName() + " from this project.")
            .setNegativeButton("Cancel", null).setPositiveButton("Delete", (d,w) -> {
                if (!isInsideProjectRoot(root, file) || !file.isFile()) { toast("Invalid file."); return; }
                if (file.delete()) { toast("File deleted."); showProjectFileManager(root, project, ""); }
                else toast("Could not delete file.");
            }).show();
    }

    private void showProjectFileDetails(File root, File file) {
        String relative = root.toURI().relativize(file.toURI()).getPath();
        String info = "Path: " + relative + "\nSize: " + formatFileSize(file.length())
            + "\nType: " + (isEditableProjectText(file) ? "Text / source" : "Binary / protected")
            + "\nLast modified: " + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ROOT).format(new java.util.Date(file.lastModified()));
        new AlertDialog.Builder(this).setTitle("File details").setMessage(info).setPositiveButton("OK", null).show();
    }

    private void collectFiles(File directory, java.util.ArrayList<File> output) {
        File[] children = directory.listFiles();
        if (children == null) return;
        java.util.Arrays.sort(children, (a,b) -> a.getName().compareToIgnoreCase(b.getName()));
        for (File child : children) {
            if (child.isDirectory()) collectFiles(child, output);
            else output.add(child);
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == 7102) {
            File root=new File(new File(getFilesDir(),"generated-projects"),safePackagePart(pendingZipProject));
            try(OutputStream out=getContentResolver().openOutputStream(uri)){
                if(out==null)throw new IOException("Cannot create destination");
                try(ZipOutputStream zip=new ZipOutputStream(out)){zipTree(root,root,zip);}
                toast("Project ZIP exported.");
            }catch(Exception e){toast("ZIP export failed: "+e.getMessage());}
            return;
        }
        if (requestCode == 7103) {
            try{unzipProject(uri,pendingZipProject);toast("Project ZIP imported successfully.");}
            catch(Exception e){toast("ZIP import failed: "+e.getMessage());}
            return;
        }
        if (requestCode != 7101) return;
        try {
            File assets = new File(libraryRoot(), "assets");
            if (!assets.exists()) assets.mkdirs();
            String raw = uri.getLastPathSegment();
            String name = raw == null ? "imported_asset" : raw.substring(raw.lastIndexOf('/') + 1);
            name = name.replaceAll("[^A-Za-z0-9._-]", "_");
            if (name.isEmpty()) name = "imported_asset";
            File target = new File(assets, System.currentTimeMillis() + "_" + name);
            try (InputStream in = getContentResolver().openInputStream(uri);                 FileOutputStream out = new FileOutputStream(target)) {
                if (in == null) throw new IOException("Cannot open selected file");
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            }
            toast("Asset imported into Nice Library.");
        } catch (Exception e) {
            new AlertDialog.Builder(this).setTitle("Asset import failed").setMessage(e.getMessage())
                .setPositiveButton("OK", null).show();
        }
    }

    private void showBuildStatus() {
        new AlertDialog.Builder(this).setTitle("Local Build Engine")
            .setMessage("On-device APK compilation is not implemented yet. The current GitHub Actions workflow builds the app in cloud CI; it is not a local phone build. Source and project planning can be saved locally.")
            .setPositiveButton("OK", null).show();
    }

    private void toast(String message) {        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }

    private void addActionTool(LinearLayout parent, String title, String description, View.OnClickListener action) {
        LinearLayout card = vertical();
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackgroundColor(Color.WHITE);
        card.addView(text(title, 16, ink, true));
        TextView desc = text(description, 13, muted, false);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.topMargin = dp(6);
        card.addView(desc, dp);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(action);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(10);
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
                transferProjectData(oldName, newName);
                moveProjectFolder(oldName, newName);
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
        copyProjectData(project, copy);
        copyProjectFolder(project, copy);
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
        clearProjectData(project);
        deleteProjectFolder(project);
        renderHome();
    }

    private String[] projectDataFields() {
        return new String[]{"brief","screens","features","source","design","schema","rules","dependencies","versionName","versionCode","minSdk","targetSdk","permissions"};
    }

    private void transferProjectData(String from, String to) {
        SharedPreferences.Editor edit = preferences.edit();
        for (String field : projectDataFields()) {
            String value = loadData(from, field, null);
            if (value != null) edit.putString(dataKey(to, field), value);
            edit.remove(dataKey(from, field));
        }
        edit.apply();
    }

    private void copyProjectData(String from, String to) {
        SharedPreferences.Editor edit = preferences.edit();
        for (String field : projectDataFields()) {
            String value = loadData(from, field, null);
            if (value != null) edit.putString(dataKey(to, field), value);
        }
        edit.apply();
    }

    private void clearProjectData(String project) {
        SharedPreferences.Editor edit = preferences.edit();
        for (String field : projectDataFields()) edit.remove(dataKey(project, field));
        edit.apply();
    }

    private File generatedProjectFolder(String project) {
        return new File(new File(getFilesDir(), "generated-projects"), safePackagePart(project));
    }

    private void moveProjectFolder(String from, String to) {
        File oldFolder = generatedProjectFolder(from), newFolder = generatedProjectFolder(to);
        if (oldFolder.exists() && !newFolder.exists()) oldFolder.renameTo(newFolder);
    }

    private void copyProjectFolder(String from, String to) {
        copyDirectory(generatedProjectFolder(from), generatedProjectFolder(to));
    }

    private void copyDirectory(File from, File to) {
        if (from == null || !from.exists()) return;
        if (from.isDirectory()) {
            if (!to.exists()) to.mkdirs();
            File[] children = from.listFiles();
            if (children != null) for (File child : children) copyDirectory(child, new File(to, child.getName()));
        } else {
            try (InputStream in = new FileInputStream(from); FileOutputStream out = new FileOutputStream(to)) {
                byte[] buffer = new byte[8192]; int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            } catch (IOException ignored) { }
        }
    }

    private void deleteProjectFolder(String project) {
        File folder = generatedProjectFolder(project);
        if (!folder.exists()) return;
        File[] children = folder.listFiles();
        if (children != null) for (File child : children) {
            if (child.isDirectory()) deleteDirectory(child);
            else child.delete();
        }
        folder.delete();
    }

    private void deleteDirectory(File folder) {
        if (folder == null || !folder.exists()) return;
        File[] children = folder.listFiles();
        if (children != null) for (File child : children) deleteDirectory(child);
        folder.delete();
    }

    @Override public void onBackPressed() {
        renderHome();
    }
}