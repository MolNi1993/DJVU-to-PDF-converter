package de.folio.djvupdf;
import java.io.IOException;
final class Decoder {
    static { System.loadLibrary("folio"); }
    interface Sink {
        /** page is 0-based; within in [0,1]. Return false to cancel. */
        boolean progress(int page, int pages, float within);
        void log(String message);
    }
    /** Converts a local DjVu file into a PDF file. Returns "pages=..;text=..;words=..;outline=..;bytes=..;damaged=1,2". */
    static native String convert(String input, String output, String title, String producer,
                                 String placeholder, boolean text, Sink sink) throws IOException;
    /** File names an indirect DjVu document needs next to its index file (empty otherwise). */
    static native String[] components(String input, Sink sink) throws IOException;
    private Decoder() {}
}
