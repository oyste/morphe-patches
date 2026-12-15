package io.github.oyste.emoji;

import android.app.Activity;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

/** A private startup hook. No data is served by this provider. */
public final class EmojiProvider extends ContentProvider implements Application.ActivityLifecycleCallbacks {
    private boolean hidden;
    private boolean right = true;
    private float vertical = 0.42f;
    private static final String TAG = "io.github.oyste.emoji.button";

    @Override public boolean onCreate() {
        Application app = (Application) getContext().getApplicationContext();
        app.registerActivityLifecycleCallbacks(this);
        return true;
    }

    @Override public void onActivityResumed(Activity activity) {
        if (activity instanceof EmojiActivity || activity.isFinishing()
                || activity.isInPictureInPictureMode()) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        View existing = decor.findViewWithTag(TAG);
        if (existing != null) {
            if (hidden) existing.setVisibility(View.GONE);
            return;
        }
        if (hidden || !(decor instanceof FrameLayout)) return;

        int size = Math.round(48 * activity.getResources().getDisplayMetrics().density);
        TextView button = new TextView(activity);
        button.setTag(TAG);
        button.setText("☺+");
        button.setTextSize(19);
        button.setTextColor(Color.WHITE);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription("Create custom emoji. Drag to move, hold to hide until Slack restarts.");
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(0xEE4A154B);
        button.setBackground(background);
        button.setElevation(size / 8f);
        button.setOnClickListener(v -> activity.startActivity(new Intent(activity, EmojiActivity.class)));
        button.setOnLongClickListener(v -> {
            hidden = true;
            v.setVisibility(View.GONE);
            Toast.makeText(activity, "Emoji button hidden until Slack restarts", Toast.LENGTH_SHORT).show();
            return true;
        });

        Runnable place = () -> {
            int margin = size / 6;
            button.setX(right ? decor.getWidth() - size - margin : margin);
            button.setY(size + Math.max(0, decor.getHeight() - 3 * size) * vertical);
        };
        decor.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> place.run());
        button.setOnTouchListener(new View.OnTouchListener() {
            final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
            float x, y, left, top;
            boolean dragging;

            @Override public boolean onTouch(View v, MotionEvent event) {
                float dx = event.getRawX() - x, dy = event.getRawY() - y;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        dragging = false;
                        x = event.getRawX();
                        y = event.getRawY();
                        left = v.getX();
                        top = v.getY();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (!dragging && Math.hypot(dx, dy) > slop) {
                            dragging = true;
                            v.cancelLongPress();
                            v.setPressed(false);
                        }
                        if (dragging) {
                            v.setX(Math.max(0, Math.min(decor.getWidth() - size, left + dx)));
                            v.setY(Math.max(size, Math.min(decor.getHeight() - 2 * size, top + dy)));
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (dragging) {
                            right = v.getX() + size / 2f >= decor.getWidth() / 2f;
                            vertical = (v.getY() - size) / Math.max(1, decor.getHeight() - 3 * size);
                            place.run();
                        }
                        break;
                }
                return dragging;
            }
        });
        decor.addView(button, new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.LEFT));
        button.post(place);
    }

    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityCreated(Activity a, Bundle b) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) {}
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
