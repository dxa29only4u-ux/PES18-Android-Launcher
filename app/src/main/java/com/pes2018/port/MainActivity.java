package com.pes2018.port;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * New entry UI hosted by the original LauncherActivity.
 *
 * The original LauncherActivity.onCreate/onResume/onPause remain in the
 * lifecycle. Its original content view is retained and can be restored for
 * the existing game-start/download/settings flow.
 */
public class MainActivity extends LauncherActivity {
    private static final int BG = 0xFF0A101B;
    private static final int PANEL = 0xFF131F2E;
    private static final int PANEL_ALT = 0xFF1A293A;
    private static final int TEXT = 0xFFF3F6FA;
    private static final int MUTED = 0xFF9CAFC2;
    private static final int ACCENT = 0xFF32D2C8;
    private static final int ACCENT_DARK = 0xFF123F45;

    private View originalLauncherView;
    private View redesignedRoot;
    private LinearLayout content;
    private String page = "HOME";
    private boolean showingOriginal = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        FrameLayout frame = findViewById(android.R.id.content);
        if (frame != null && frame.getChildCount() > 0) {
            originalLauncherView = frame.getChildAt(0);
        }

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        redesignedRoot = createRoot();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!showingOriginal && redesignedRoot != null) {
            setContentView(redesignedRoot);
        }
    }

    @Override
    protected void onPause() {
        // Let the original LauncherActivity lifecycle see its own view tree.
        if (!showingOriginal && originalLauncherView != null) {
            setContentView(originalLauncherView);
        }
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (showingOriginal) {
            showingOriginal = false;
            setContentView(redesignedRoot);
            return;
        }
        super.onBackPressed();
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable surface(int color, int radius, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (stroke != 0) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private View createRoot() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(dp(18), dp(14), dp(18), dp(14));
        root.setBackgroundColor(BG);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.VERTICAL);
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.addView(nav, new LinearLayout.LayoutParams(dp(158), -1));

        nav.addView(text("PES 2018", 23, ACCENT, true),
                new LinearLayout.LayoutParams(-1, dp(46)));
        nav.addView(text("NATIVE ANDROID", 9, MUTED, true),
                new LinearLayout.LayoutParams(-1, dp(22)));
        addNav(nav, "HOME");
        addNav(nav, "CONTROLS");
        addNav(nav, "HUD");

        nav.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
        TextView footer = text("ORIGINAL ENGINE\nAND ASSETS", 9, MUTED, true);
        footer.setGravity(Gravity.BOTTOM | Gravity.LEFT);
        nav.addView(footer, new LinearLayout.LayoutParams(-1, dp(42)));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(4), dp(8), dp(4));
        root.addView(content, new LinearLayout.LayoutParams(0, -1, 1));
        renderPage();
        return root;
    }

    private void addNav(LinearLayout nav, String label) {
        boolean selected = label.equals(page);
        TextView item = text(label, 12, selected ? ACCENT : MUTED, true);
        item.setPadding(dp(12), 0, dp(8), 0);
        item.setBackground(surface(selected ? ACCENT_DARK : Color.TRANSPARENT, 10,
                selected ? 0xFF287D7F : 0));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(42));
        params.topMargin = dp(9);
        nav.addView(item, params);
        item.setOnClickListener(v -> {
            page = label;
            redesignedRoot = createRoot();
            setContentView(redesignedRoot);
        });
    }

    private void renderPage() {
        content.removeAllViews();
        content.addView(text("PRO EVOLUTION SOCCER 2018     /     " + page,
                        12, MUTED, true),
                new LinearLayout.LayoutParams(-1, dp(34)));
        View divider = new View(this);
        divider.setBackgroundColor(0xFF263647);
        content.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));

        if ("HOME".equals(page)) renderHome();
        else if ("CONTROLS".equals(page)) renderControls();
        else renderHud();
    }

    private void addAction(LinearLayout parent, String title, String subtitle,
                           boolean primary, Runnable run) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(18), dp(12), dp(18), dp(12));
        item.setBackground(surface(primary ? ACCENT_DARK : PANEL_ALT, 14,
                primary ? 0xFF287D7F : 0xFF293B4E));
        item.setClickable(true);
        item.setFocusable(true);
        item.addView(text(title, 15, primary ? ACCENT : TEXT, true),
                new LinearLayout.LayoutParams(-1, -2));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView detail = text(subtitle, 11, MUTED, false);
            LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-1, -2);
            detailParams.topMargin = dp(3);
            item.addView(detail, detailParams);
        }
        item.setOnClickListener(v -> run.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(62));
        params.topMargin = dp(8);
        parent.addView(item, params);
    }

    private void renderHome() {
        TextView title = text("THE GAME.\nYOUR WAY.", 30, TEXT, true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, dp(100));
        titleParams.topMargin = dp(20);
        content.addView(title, titleParams);
        content.addView(text("PES 2018 native Android port", 14, MUTED, false),
                new LinearLayout.LayoutParams(-1, dp(28)));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(22), dp(17), dp(22), dp(17));
        hero.setBackground(surface(PANEL, 18, 0xFF26394C));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, 0, 1);
        heroParams.topMargin = dp(16);
        content.addView(hero, heroParams);

        hero.addView(text("MATCH DAY", 21, ACCENT, true),
                new LinearLayout.LayoutParams(-1, dp(36)));
        TextView description = text(
                "Keep the original engine, renderer and game flow. Open the original menu whenever you need the built-in launch and setup options.",
                13, MUTED, false);
        description.setMaxWidth(dp(540));
        description.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(-1, 0, 1);
        descriptionParams.topMargin = dp(8);
        hero.addView(description, descriptionParams);
        addAction(hero, "KICK OFF  /  ORIGINAL MENU",
                "Open the existing PES launcher screen", true,
                this::showOriginalLauncher);

        LinearLayout quick = new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams quickParams = new LinearLayout.LayoutParams(-1, dp(74));
        quickParams.topMargin = dp(10);
        content.addView(quick, quickParams);
        addQuick(quick, "CONTROLS", "Edit touch controls",
                () -> openOriginal("com.pes2018.port.ControlsEditorActivity"));
        addQuick(quick, "HUD", "Edit performance HUD",
                () -> openOriginal("com.pes2018.port.HudEditorActivity"));
    }

    private void addQuick(LinearLayout parent, String title, String subtitle, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(8), dp(14), dp(8));
        card.setBackground(surface(PANEL_ALT, 13, 0xFF293B4E));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
        params.rightMargin = dp(8);
        parent.addView(card, params);
        card.addView(text(title, 13, TEXT, true));
        card.addView(text(subtitle, 10, MUTED, false));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> action.run());
    }

    private void renderControls() {
        addSectionTitle("CONTROL SETUP",
                "Use the existing touch-control editor and controller mapper. No replacement input layer is introduced.");
        addAction(content, "EDIT ON-SCREEN CONTROLS",
                "Position, size and opacity from the original editor", true,
                () -> openOriginal("com.pes2018.port.ControlsEditorActivity"));
        addAction(content, "PHYSICAL CONTROLLER MAPPING",
                "Configure connected gamepad buttons", false,
                () -> openOriginal("com.pes2018.port.ControllerMapActivity"));
        addAction(content, "OPEN ORIGINAL GAME MENU",
                "Return to the built-in launcher screen", false,
                this::showOriginalLauncher);
    }

    private void renderHud() {
        addSectionTitle("PERFORMANCE HUD",
                "Open the original HUD editor so its native sampling and save format remain unchanged.");
        addAction(content, "EDIT HUD LAYOUT",
                "Position and configure the existing on-screen HUD", true,
                () -> openOriginal("com.pes2018.port.HudEditorActivity"));
        addAction(content, "OPEN ORIGINAL GAME MENU",
                "Return to the built-in launcher screen", false,
                this::showOriginalLauncher);
    }

    private void addSectionTitle(String title, String description) {
        TextView heading = text(title, 25, TEXT, true);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(-1, dp(66));
        headingParams.topMargin = dp(18);
        content.addView(heading, headingParams);
        TextView detail = text(description, 13, MUTED, false);
        detail.setMaxWidth(dp(650));
        detail.setLineSpacing(dp(3), 1f);
        content.addView(detail, new LinearLayout.LayoutParams(-1, dp(54)));
    }

    private void showOriginalLauncher() {
        if (originalLauncherView == null) {
            Toast.makeText(this, "Original launcher view was not captured", Toast.LENGTH_LONG).show();
            return;
        }
        showingOriginal = true;
        setContentView(originalLauncherView);
    }

    private void openOriginal(String className) {
        try {
            Intent intent = new Intent();
            intent.setClassName(getPackageName(), className);
            startActivity(intent);
        } catch (Exception error) {
            Toast.makeText(this,
                    "Unable to open " + className.substring(className.lastIndexOf('.') + 1),
                    Toast.LENGTH_LONG).show();
        }
    }
}
