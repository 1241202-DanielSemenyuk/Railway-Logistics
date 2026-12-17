package importer;

import java.util.ArrayList;
import java.util.List;

/**
 * Quote-aware CSV splitter that supports either comma or semicolon delimiters.
 * It tries comma first; if the result length != expectedColumns, tries semicolon.
 */
public final class CSVSplitter {
    private CSVSplitter() {}

    public static String[] split(String line, int expectedColumns) {
        String[] comma = splitBy(line, ',', '"');
        if (expectedColumns <= 0 || comma.length == expectedColumns) return comma;
        String[] semi = splitBy(line, ';', '"');
        return semi;
    }

    private static String[] splitBy(String line, char delimiter, char quote) {
        List<String> cols = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == quote) {
                // handle escaped quotes "" inside a quoted field
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == quote) {
                    sb.append(quote);
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == delimiter && !inQuotes) {
                cols.add(trimOuterQuotes(sb.toString(), quote));
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        cols.add(trimOuterQuotes(sb.toString(), quote));
        return cols.toArray(new String[0]);
    }

    private static String trimOuterQuotes(String s, char quote) {
        String t = s.trim();
        if (t.length() >= 2 && t.charAt(0) == quote && t.charAt(t.length() - 1) == quote) {
            return t.substring(1, t.length() - 1);
        }
        return t;
    }
}
