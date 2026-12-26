package com.remastered.ios6;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private final List<ResolveInfo> apps = new ArrayList<ResolveInfo>();
    private PackageManager pm;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        pm = getPackageManager();
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(Color.rgb(25, 75, 135));
            getWindow().setNavigationBarColor(Color.rgb(15, 35, 65));
        }
        loadApps();
        buildHome();
    }

    private void loadApps() {
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = pm.queryIntentActivities(query, 0);
        Collections.sort(found, new Comparator<ResolveInfo>() {
            public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString());
            }
        });
        apps.clear();
        for (ResolveInfo item : found) {
            if (!item.activityInfo.packageName.equals(getPackageName())) apps.add(item);
        }
    }

    private GradientDrawable gradient(int top, int bottom, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, bottom});
        d.setCornerRadius(radius);
        d.setStroke(1, 0x55FFFFFF);
        return d;
    }

    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setShadowLayer(2, 1, 2, 0x99000000);
        return t;
    }

    private void buildHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(10, 12, 10, 10);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF72C9F4, 0xFF2878C8, 0xFF123C83}));
        setContentView(root);

        TextView date = label("iOS 6  •  Remastered", 20, Color.WHITE);
        date.setTypeface(Typeface.DEFAULT_BOLD);
        date.setPadding(0, 8, 0, 18);
        root.addView(date, new LinearLayout.LayoutParams(-1, 52));

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setVerticalSpacing(18);
        grid.setHorizontalSpacing(8);
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setSelector(android.R.color.transparent);
        grid.setAdapter(new AppAdapter());
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(6, 8, 6, 8);
        dock.setBackground(gradient(0xCCB7D8EC, 0xCC527DA8, 22));
        String[] names = {"Phone", "Messages", "Browser", "Camera"};
        int[] colors = {0xFF43B84A, 0xFF55B96A, 0xFF3B91D1, 0xFF555D68};
        for (int i = 0; i < names.length; i++) {
            final String wanted = names[i];
            TextView item = label(names[i], 11, Color.WHITE);
            item.setTypeface(Typeface.DEFAULT_BOLD);
            item.setBackground(gradient(colors[i], darken(colors[i]), 15));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 58, 1);
            p.setMargins(4, 0, 4, 0);
            dock.addView(item, p);
            item.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { launchByName(wanted); }
            });
        }
        root.addView(dock, new LinearLayout.LayoutParams(-1, 72));
    }

    private int darken(int c) {
        return Color.rgb((int)(Color.red(c)*0.72), (int)(Color.green(c)*0.72), (int)(Color.blue(c)*0.72));
    }

    private void launchByName(String wanted) {
        String key = wanted.toLowerCase();
        for (ResolveInfo app : apps) {
            String name = app.loadLabel(pm).toString().toLowerCase();
            if ((key.equals("browser") && (name.contains("browser") || name.contains("chrome")))
                    || (key.equals("phone") && (name.contains("phone") || name.contains("dial")))
                    || (key.equals("messages") && (name.contains("message") || name.contains("sms")))
                    || (key.equals("camera") && name.contains("camera"))) {
                launch(app); return;
            }
        }
        Toast.makeText(this, wanted + " app not found", Toast.LENGTH_SHORT).show();
    }

    private void launch(ResolveInfo app) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setClassName(app.activityInfo.packageName, app.activityInfo.name);
        try { startActivity(intent); }
        catch (Exception e) { Toast.makeText(this, "Cannot open app", Toast.LENGTH_SHORT).show(); }
    }

    private class AppAdapter extends BaseAdapter {
        public int getCount() { return apps.size(); }
        public Object getItem(int position) { return apps.get(position); }
        public long getItemId(int position) { return position; }

        public View getView(final int position, View recycled, android.view.ViewGroup parent) {
            LinearLayout cell = new LinearLayout(MainActivity.this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            ResolveInfo app = apps.get(position);
            android.widget.ImageView icon = new android.widget.ImageView(MainActivity.this);
            try { icon.setImageDrawable(app.loadIcon(pm)); } catch (Exception ignored) {}
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(54, 54);
            icon.setBackground(gradient(0x99FFFFFF, 0x33FFFFFF, 13));
            icon.setPadding(5, 5, 5, 5);
            cell.addView(icon, ip);
            TextView name = label(app.loadLabel(pm).toString(), 10, Color.WHITE);
            name.setMaxLines(2);
            name.setPadding(0, 3, 0, 0);
            cell.addView(name, new LinearLayout.LayoutParams(-1, 34));
            cell.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { launch(apps.get(position)); }
            });
            cell.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View v) {
                    Toast.makeText(MainActivity.this, apps.get(position).loadLabel(pm), Toast.LENGTH_SHORT).show();
                    return true;
                }
            });
            return cell;
        }
    }
}
