package de.folio.djvupdf;

import static org.junit.Assert.*;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Start language and first-start language selection of each edition. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class LanguageTest {
    @Before public void clean() { Folio.prefs.edit().clear().commit(); QueueStore.clear(); }

    @Test public void defaultLanguageMatchesEdition() {
        assertEquals(BuildConfig.LANGUAGE_PICKER ? "en" : "de", Folio.lang());
        assertEquals(BuildConfig.LANGUAGE_PICKER, Folio.needsLanguageChoice());
    }

    @Test public void firstStartShowsLanguageScreenOnlyInPublicEdition() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        List<String> texts = texts(a.getWindow().getDecorView());
        if (BuildConfig.LANGUAGE_PICKER) {
            assertTrue(texts.contains("Choose your language"));
            for (String name : Folio.NAMES) assertTrue(name, texts.contains(name));
        } else {
            assertTrue(texts.contains("In PDF konvertieren"));
        }
    }

    @Test public void chosenLanguageIsUsedAndPickerDisappears() {
        Folio.prefs.edit().putString("lang", "fr").commit();
        assertFalse(Folio.needsLanguageChoice());
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        List<String> texts = texts(a.getWindow().getDecorView());
        assertTrue(texts.contains("Convertir en PDF"));
        assertFalse(texts.contains("Choose your language"));
    }

    static List<String> texts(View v) {
        List<String> out = new ArrayList<>();
        if (v instanceof TextView) out.add(((TextView) v).getText().toString());
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) out.addAll(texts(((ViewGroup) v).getChildAt(i)));
        return out;
    }
}
