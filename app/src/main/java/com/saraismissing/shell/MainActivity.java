package com.saraismissing.shell;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.WindowCompat;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MainActivity extends ComponentActivity {
    private static final int BACKGROUND = Color.rgb(8, 17, 27);
    private static final int SURFACE = Color.rgb(17, 30, 43);
    private static final int TEXT = Color.rgb(232, 237, 244);
    private static final int MUTED = Color.rgb(154, 169, 186);
    private static final int ACCENT = Color.rgb(185, 201, 221);

    private boolean drawerVisible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);

        showHome();
    }

    private void showHome() {
        drawerVisible = false;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(BACKGROUND);
        page.setPadding(dp(26), dp(34), dp(26), dp(26));

        TextView brand = text("SIM", 34, TEXT, true);
        page.addView(brand, matchWrap());

        TextView subtitle = text("CASCA ANDROID", 12, MUTED, true);
        subtitle.setLetterSpacing(0.18f);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.topMargin = dp(5);
        page.addView(subtitle, subtitleParams);

        View separator = new View(this);
        separator.setBackgroundColor(SURFACE);
        LinearLayout.LayoutParams separatorParams =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        separatorParams.topMargin = dp(28);
        separatorParams.bottomMargin = dp(24);
        page.addView(separator, separatorParams);

        TextView emptyTitle = text("TELA INICIAL VAZIA", 16, TEXT, true);
        page.addView(emptyTitle, matchWrap());

        TextView description = text(
                "A casca foi iniciada sem aplicativos internos, sem tela de bloqueio própria "
                        + "e sem a mecânica de toque prolongado.",
                14, MUTED, false);
        description.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams descriptionParams = matchWrap();
        descriptionParams.topMargin = dp(12);
        page.addView(description, descriptionParams);

        View flexibleSpace = new View(this);
        page.addView(flexibleSpace, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button appsButton = actionButton("ABRIR APLICATIVOS");
        appsButton.setOnClickListener(view -> showAppDrawer());
        page.addView(appsButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));

        TextView footer = text("TOQUE SIMPLES PARA ABRIR  •  SEM AÇÃO DE TOQUE LONGO",
                10, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = matchWrap();
        footerParams.topMargin = dp(18);
        page.addView(footer, footerParams);

        setContentView(page);
    }

    private void showAppDrawer() {
        drawerVisible = true;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(BACKGROUND);
        page.setPadding(dp(18), dp(24), dp(18), dp(16));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView heading = text("APLICATIVOS", 22, TEXT, true);
        header.addView(heading, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button backButton = actionButton("INÍCIO");
        backButton.setOnClickListener(view -> showHome());
        header.addView(backButton, new LinearLayout.LayoutParams(dp(92), dp(44)));
        page.addView(header, matchWrap());

        TextView help = text("Toque uma vez em um ícone para abrir o aplicativo.",
                13, MUTED, false);
        LinearLayout.LayoutParams helpParams = matchWrap();
        helpParams.topMargin = dp(8);
        helpParams.bottomMargin = dp(14);
        page.addView(help, helpParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        grid.setUseDefaultMargins(false);
        grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);

        List<ResolveInfo> apps = findLaunchableApps();
        if (apps.isEmpty()) {
            TextView empty = text("Nenhum aplicativo com atalho de abertura foi encontrado.",
                    14, MUTED, false);
            empty.setPadding(dp(8), dp(20), dp(8), dp(20));
            grid.addView(empty);
        } else {
            PackageManager packageManager = getPackageManager();
            for (ResolveInfo info : apps) {
                grid.addView(createAppTile(info, packageManager), tileParams());
            }
        }

        scroll.addView(grid);
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView note = text("A casca não instala nem remove aplicativos do Android.",
                11, MUTED, false);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteParams = matchWrap();
        noteParams.topMargin = dp(10);
        page.addView(note, noteParams);

        setContentView(page);
    }

    private List<ResolveInfo> findLaunchableApps() {
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> results = new ArrayList<>(
                getPackageManager().queryIntentActivities(launcherIntent, 0));

        String ownPackage = getPackageName();
        for (int index = results.size() - 1; index >= 0; index--) {
            ResolveInfo info = results.get(index);
            if (info.activityInfo == null
                    || ownPackage.equals(info.activityInfo.packageName)) {
                results.remove(index);
            }
        }

        PackageManager packageManager = getPackageManager();
        Collator collator = Collator.getInstance();
        Collections.sort(results, (left, right) -> collator.compare(
                left.loadLabel(packageManager).toString(),
                right.loadLabel(packageManager).toString()));

        return results;
    }

    private View createAppTile(ResolveInfo info, PackageManager packageManager) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(5), dp(12), dp(5), dp(10));
        tile.setBackgroundColor(SURFACE);
        tile.setClickable(true);
        tile.setFocusable(true);

        ImageView icon = new ImageView(this);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try {
            Drawable appIcon = info.loadIcon(packageManager);
            icon.setImageDrawable(appIcon);
        } catch (RuntimeException ignored) {
            icon.setImageResource(android.R.drawable.sym_def_app_icon);
        }
        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(46), dp(46));
        tile.addView(icon, iconParams);

        TextView label = text(info.loadLabel(packageManager).toString(), 12, TEXT, false);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        label.setPadding(0, dp(8), 0, 0);
        tile.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String packageName = info.activityInfo.packageName;
        String className = info.activityInfo.name;
        tile.setContentDescription("Abrir " + label.getText());
        tile.setOnClickListener(view -> launchApp(packageName, className));

        // Não há listener de toque longo, GestureDetector ou indicador de carregamento.
        // O evento de clique normal é o único gesto tratado por cada ícone.
        return tile;
    }

    private void launchApp(String packageName, String className) {
        Intent launchIntent = new Intent(Intent.ACTION_MAIN);
        launchIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        launchIntent.setClassName(packageName, className);
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(launchIntent);
        } catch (ActivityNotFoundException | SecurityException error) {
            Toast.makeText(this, "Não foi possível abrir esse aplicativo.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private Button actionButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(BACKGROUND);
        button.setAllCaps(false);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        button.setMinHeight(dp(44));
        button.setPadding(dp(12), 0, dp(12), 0);
        return button;
    }

    private TextView text(String value, float sizeSp, int color, boolean bold) {
        TextView result = new TextView(this);
        result.setText(value);
        result.setTextSize(sizeSp);
        result.setTextColor(color);
        if (bold) {
            result.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return result;
    }

    private GridLayout.LayoutParams tileParams() {
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = dp(116);
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(dp(4), dp(4), dp(4), dp(4));
        return params;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onBackPressed() {
        if (drawerVisible) {
            showHome();
        } else {
            super.onBackPressed();
        }
    }
}
