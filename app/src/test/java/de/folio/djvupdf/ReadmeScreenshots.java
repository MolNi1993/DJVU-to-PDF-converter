package de.folio.djvupdf;

import static org.robolectric.Shadows.shadowOf;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.ScrollView;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;

/**
 * Renders the README screenshots of the public edition with invented example files.
 * Runs only with: gradlew testGithubReleaseUnitTest -PreadmeScreenshots=true (output: build/screenshots).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ReadmeScreenshots {
    private static final String[] LANGUAGES = {"en", "fr", "de", "ru", "zh", "hi"};
    private static final String[] FILES = {"Atlas 1891.djvu", "Herbarium.djvu", "Logbook vol. 2.djv", "Manual.djvu"};

    @Test public void render() throws Exception {
        Assume.assumeTrue("true".equals(System.getProperty("readmeScreenshots")));
        Assume.assumeTrue(BuildConfig.LANGUAGE_PICKER);
        File dir = new File(System.getProperty("screenshotDir", "build/screenshots"));

        Folio.prefs.edit().clear().commit();
        QueueStore.clear();
        idle(ConvertService.class);
        MainActivity first = Robolectric.buildActivity(MainActivity.class).setup().get();
        save(capture(first), new File(dir, "first-start.png"));

        for (String lang : LANGUAGES) {
            Folio.prefs.edit().clear().putString("lang", lang).commit();
            Context ui = Folio.localized(Folio.app);

            fillQueue(ui, false);
            ConvertService.running = true; ConvertService.stopping = false;
            ConvertService.fraction = 0.43; ConvertService.started = SystemClock.elapsedRealtime() - 157_000; ConvertService.ended = 0;
            ConvertService.current = FILES[1]; ConvertService.page = 37; ConvertService.pages = 118;
            MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
            save(capture(a), new File(dir, lang + "/1_converting.png"));

            fillQueue(ui, true);
            long now = SystemClock.elapsedRealtime();
            ConvertService.running = false; ConvertService.fraction = 1; ConvertService.started = now - 412_000; ConvertService.ended = now;
            ConvertService.done = 4; ConvertService.failed = 0;
            MainActivity b = Robolectric.buildActivity(MainActivity.class).setup().get();
            save(capture(b), new File(dir, lang + "/2_done.png"));

            Bitmap base = capture(b);
            Options.settings(b);
            shadowOf(Looper.getMainLooper()).idle();
            Dialog d = ShadowDialog.getLatestDialog();
            save(overlay(base, d.getWindow().getDecorView()), new File(dir, lang + "/3_settings.png"));
            d.dismiss();
        }
        ConvertService.running = false; ConvertService.started = 0;
    }

    private static Uri doc(String name) {
        return Uri.parse("content://com.android.externalstorage.documents/document/" + Uri.encode("primary:Documents/Scans/" + name));
    }

    private static void fillQueue(Context ui, boolean finished) {
        QueueStore.clear();
        for (String n : FILES) QueueStore.add(new QueueStore.Entry(doc(n), n, null));
        List<QueueStore.Entry> all = QueueStore.all();
        QueueStore.finished(all.get(0), doc("Atlas 1891.pdf").toString(), "", "");
        if (!finished) return;
        QueueStore.finished(all.get(1), doc("Herbarium.pdf").toString(), "", "");
        QueueStore.finished(all.get(2), doc("Logbook vol. 2.pdf").toString(), "", ui.getString(R.string.damaged_pages, 3, 64, "12–14"));
        QueueStore.finished(all.get(3), doc("Manual.pdf").toString(), "", "");
    }

    private static void idle(Class<?> ignored) { shadowOf(Looper.getMainLooper()).idle(); }

    private static Bitmap capture(MainActivity a) {
        shadowOf(Looper.getMainLooper()).idle();
        View root = a.getWindow().getDecorView();
        int w = a.getResources().getDisplayMetrics().widthPixels, h = a.getResources().getDisplayMetrics().heightPixels;
        root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, w, h);
        ScrollView scroll = find(root);
        if (scroll != null) {
            scroll.setVerticalScrollBarEnabled(false);
        }
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(bm));
        return bm;
    }

    private static ScrollView find(View v) {
        if (v instanceof ScrollView) return (ScrollView) v;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) { ScrollView s = find(g.getChildAt(i)); if (s != null) return s; }
        }
        return null;
    }

    /** The dialog as Android shows it: centred over the dimmed main screen. */
    private static Bitmap overlay(Bitmap base, View dialog) {
        int w = base.getWidth(), h = base.getHeight();
        int dw = Math.round(w * 0.92f);
        dialog.measure(View.MeasureSpec.makeMeasureSpec(dw, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(Math.round(h * 0.9f), View.MeasureSpec.AT_MOST));
        dialog.layout(0, 0, dw, dialog.getMeasuredHeight());
        Bitmap out = base.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        c.drawColor(0x8c000000);
        c.translate((w - dw) / 2f, (h - dialog.getMeasuredHeight()) / 2f);
        dialog.draw(c);
        return out;
    }

    private static void save(Bitmap bm, File f) throws Exception {
        f.getParentFile().mkdirs();
        try (FileOutputStream out = new FileOutputStream(f)) { bm.compress(Bitmap.CompressFormat.PNG, 100, out); }
    }
}
