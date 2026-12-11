package de.folio.djvupdf;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Looper;
import android.widget.Button;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.nio.file.Files;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;

/** Reset, result notification, log housekeeping and translated dialog buttons (new in V3). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class V3FeaturesTest {
    @Before public void clean() {
        Folio.prefs.edit().clear().putString("lang", "de").commit();
        QueueStore.clear();
        ConvertService.running = false; ConvertService.stopping = false; ConvertService.userStop = false; ConvertService.timedOut = false;
        ConvertService.started = 0; ConvertService.total = 0; ConvertService.done = 0; ConvertService.failed = 0;
        MainActivity.visible = false;
        Folio.deleteLogs();
    }
    @After public void done() { MainActivity.visible = false; }

    private static Uri doc(String name) {
        return Uri.parse("content://com.android.externalstorage.documents/document/" + Uri.encode("primary:Documents/Test/" + name));
    }

    private static MainActivity start() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        shadowOf(Looper.getMainLooper()).idle();
        return a;
    }

    private static Button button(MainActivity a, String text) {
        for (android.view.View v : a.getWindow().getDecorView().getTouchables())
            if (v instanceof Button && text.contentEquals(((Button) v).getText())) return (Button) v;
        fail("button not found: " + text);
        return null;
    }

    // 1.5 Reset: asks first, then clears queue, output folder and granted permissions.
    @Test public void resetAsksAndClearsEverything() {
        QueueStore.add(new QueueStore.Entry(doc("A.djvu"), "A.djvu", null));
        QueueStore.save();
        Folio.prefs.edit().putString("output", "content://com.android.externalstorage.documents/tree/primary%3AOut")
            .putString("outputLabel", "Out").commit();
        Uri tree = Uri.parse("content://com.android.externalstorage.documents/tree/primary%3AOut");
        Folio.app.getContentResolver().takePersistableUriPermission(tree, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        assertEquals(1, Folio.app.getContentResolver().getPersistedUriPermissions().size());

        MainActivity a = start();
        button(a, "Zurücksetzen").performClick();
        shadowOf(Looper.getMainLooper()).idle();
        AlertDialog d = (AlertDialog) ShadowDialog.getLatestDialog();
        assertNotNull(d);
        assertEquals("Eingaben zurücksetzen?", shadowOf(d).getTitle().toString());
        assertEquals(1, QueueStore.all().size()); // nothing happens before the confirmation
        d.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();

        assertTrue(QueueStore.all().isEmpty());
        assertFalse(Folio.prefs.contains("output"));
        assertFalse(Folio.prefs.contains("outputLabel"));
        assertTrue(Folio.app.getContentResolver().getPersistedUriPermissions().isEmpty());
        assertEquals("Eingaben zurückgesetzt", ShadowToast.getTextOfLatestToast());
    }

    @Test public void resetCanBeCancelled() {
        QueueStore.add(new QueueStore.Entry(doc("B.djvu"), "B.djvu", null));
        MainActivity a = start();
        button(a, "Zurücksetzen").performClick();
        AlertDialog d = (AlertDialog) ShadowDialog.getLatestDialog();
        d.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        assertEquals(1, QueueStore.all().size());
    }

    // Result notification when the app is not on screen.
    private static Notification result() {
        NotificationManager nm = Folio.app.getSystemService(NotificationManager.class);
        return shadowOf(nm).getNotification(ConvertService.RESULT_ID);
    }

    private static void finish(boolean visible, boolean userStop, boolean stopping, boolean timedOut) throws Exception {
        ConvertService s = Robolectric.buildService(ConvertService.class).get();
        ConvertService.total = 3; ConvertService.done = 2; ConvertService.failed = 1;
        MainActivity.visible = visible; ConvertService.userStop = userStop; ConvertService.stopping = stopping; ConvertService.timedOut = timedOut;
        Method m = ConvertService.class.getDeclaredMethod("notifyResult");
        m.setAccessible(true);
        m.invoke(s);
    }

    @Test public void resultNotificationWhenInBackground() throws Exception {
        finish(false, false, false, false);
        Notification n = result();
        assertNotNull(n);
        assertEquals("Konvertierung abgeschlossen", n.extras.getCharSequence(Notification.EXTRA_TITLE).toString());
        assertEquals("Erstellt 2 · Fehler 1", n.extras.getCharSequence(Notification.EXTRA_TEXT).toString());
        assertTrue((n.flags & Notification.FLAG_AUTO_CANCEL) != 0);
        assertNotNull(n.contentIntent);
    }

    @Test public void resultNotificationFollowsLanguageAndReason() throws Exception {
        Folio.prefs.edit().putString("lang", "en").commit();
        finish(false, false, true, true);
        assertEquals("Stopped by Android after 6 hours", result().extras.getCharSequence(Notification.EXTRA_TITLE).toString());
    }

    @Test public void noResultNotificationWhenVisibleOrStoppedByUser() throws Exception {
        finish(true, false, false, false);
        assertNull(result());
        finish(false, true, true, false);
        assertNull(result());
    }

    @Test public void openingTheAppRemovesTheResultNotification() throws Exception {
        finish(false, false, false, false);
        assertNotNull(result());
        start();
        assertTrue(MainActivity.visible);
        assertNull(result());
    }

    // 1.2 Debug log housekeeping.
    @Test public void logFileIsCreatedOnlyWhenSomethingIsLogged() {
        Folio.session();
        File current = Folio.log;
        assertTrue("session line written while logging is active", current.isFile());
        assertTrue(new String(read(current), StandardCharsets.UTF_8).contains("SESSION"));
        // Outside the logging window nothing is written and no file appears.
        Folio.until = 0; Folio.manual = false;
        Folio.log = new File(Folio.logDir(), "Folio-test-silent.txt");
        Folio.event("TEST", "silent");
        assertFalse(Folio.log.exists());
    }

    @Test public void oldAndEmptyLogsArePrunedButNotTheCurrentOne() throws Exception {
        long now = System.currentTimeMillis();
        File old = write("Folio-old.txt", "x"), recent = write("Folio-recent.txt", "x"), empty = write("Folio-empty.txt", "");
        old.setLastModified(now - 31L * 86400000L);
        recent.setLastModified(now - 29L * 86400000L);
        File current = write("Folio-current.txt", "");
        Folio.log = current;
        Folio.prune(now);
        assertFalse(old.exists());
        assertFalse(empty.exists());
        assertTrue(recent.exists());
        assertTrue(current.exists());
    }

    @Test public void deleteAllLogsFromTheLogList() throws Exception {
        write("Folio-1.txt", "a"); write("Folio-2.txt", "b");
        MainActivity a = start();
        Options.logs(a);
        shadowOf(Looper.getMainLooper()).idle();
        AlertDialog list = (AlertDialog) ShadowDialog.getLatestDialog();
        Button all = list.getButton(AlertDialog.BUTTON_NEUTRAL);
        assertEquals("Alle löschen", all.getText().toString());
        all.performClick();
        shadowOf(Looper.getMainLooper()).idle();
        AlertDialog confirm = (AlertDialog) ShadowDialog.getLatestDialog();
        assertNotSame(list, confirm);
        confirm.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        for (File f : Folio.logFiles()) assertTrue("only the current session may start a new file", f.equals(Folio.log));
        assertTrue(ShadowToast.getTextOfLatestToast().startsWith("Gelöscht · "));
    }

    @Test public void emptyLogListSaysSo() {
        MainActivity a = start();
        Folio.deleteLogs();
        Options.logs(a);
        shadowOf(Looper.getMainLooper()).idle();
        AlertDialog d = (AlertDialog) ShadowDialog.getLatestDialog();
        assertEquals("Keine Protokolle vorhanden.", shadowOf(d).getMessage().toString());
    }

    // Dialog buttons use the app's own translations.
    @Test public void messageButtonFollowsAppLanguage() throws Exception {
        for (String[] c : new String[][]{{"hi", "ठीक है"}, {"ru", "ОК"}, {"de", "OK"}, {"ar", "حسنًا"}}) {
            Folio.prefs.edit().putString("lang", c[0]).commit();
            MainActivity a = start();
            Method m = MainActivity.class.getDeclaredMethod("message", String.class, String.class);
            m.setAccessible(true);
            m.invoke(a, "t", "m");
            shadowOf(Looper.getMainLooper()).idle();
            AlertDialog d = (AlertDialog) ShadowDialog.getLatestDialog();
            assertEquals(c[0], c[1], d.getButton(AlertDialog.BUTTON_POSITIVE).getText().toString());
            d.dismiss();
        }
    }

    // 1.3 All 11 languages have the same keys and placeholders.
    @Test public void allLanguagesComplete() throws Exception {
        File res = new File("src/main/res");
        Map<String, String> base = strings(new File(res, "values/strings.xml"));
        String[] langs = {"en", "zh", "hi", "es", "fr", "ar", "bn", "pt", "ru", "ur"};
        assertEquals(11, Folio.CODES.length);
        for (String l : langs) {
            Map<String, String> t = strings(new File(res, "values-" + l + "/strings.xml"));
            assertEquals(l, new TreeSet<>(base.keySet()), new TreeSet<>(t.keySet()));
            for (String k : base.keySet()) assertEquals(l + ":" + k, placeholders(base.get(k)), placeholders(t.get(k)));
        }
    }

    private static Map<String, String> strings(File f) throws Exception {
        Map<String, String> m = new TreeMap<>();
        Matcher x = Pattern.compile("<string name=\"([^\"]+)\"[^>]*>(.*?)</string>", Pattern.DOTALL).matcher(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
        while (x.find()) m.put(x.group(1), x.group(2));
        return m;
    }

    private static List<String> placeholders(String s) {
        List<String> out = new java.util.ArrayList<>();
        Matcher m = Pattern.compile("%\\d*\\$?[ds]").matcher(s);
        while (m.find()) out.add(m.group());
        java.util.Collections.sort(out);
        return out;
    }

    private static File write(String name, String text) throws Exception {
        File f = new File(Folio.logDir(), name);
        try (FileOutputStream o = new FileOutputStream(f)) { o.write(text.getBytes(StandardCharsets.UTF_8)); }
        return f;
    }

    private static byte[] read(File f) {
        try { return Files.readAllBytes(f.toPath()); } catch (Exception e) { throw new RuntimeException(e); }
    }
}
