package org.comp2059.pong.history;

import java.util.ArrayList;
import java.util.List;

/** Encodes one physical CSV row; player names cannot contain control characters or line breaks. */
final class CsvRows {
    private CsvRows() { }

    /**
     * Encodes every field as quoted CSV, doubling embedded quote characters.
     * @param fields non-null fields in column order
     * @return one physical row without a line terminator
     */
    static String write(List<String> fields) {
        List<String> quoted = new ArrayList<>();
        for (String field : fields) quoted.add("\"" + field.replace("\"", "\"\"") + "\"");
        return String.join(",", quoted);
    }

    /**
     * Decodes one physical CSV row, accepting quoted and unquoted fields.
     * @param line row without its line terminator
     * @return decoded fields in column order, including empty fields
     * @throws IllegalArgumentException for malformed quoting
     */
    static List<String> read(String line) {
        List<String> result = new ArrayList<>();
        int position = 0;
        do {
            Field field = field(line, position);
            result.add(field.text);
            position = field.next;
        } while (position <= line.length());
        return result;
    }

    private static Field field(String line, int start) {
        StringBuilder text = new StringBuilder();
        if (start == line.length()) return new Field("", start + 1);
        if (line.charAt(start) != '"') {
            int end = line.indexOf(',', start);
            if (end < 0) end = line.length();
            String value = line.substring(start, end);
            if (value.indexOf('"') >= 0) throw new IllegalArgumentException("Unexpected quote");
            return new Field(value, end + 1);
        }
        int i = start + 1;
        while (i < line.length()) {
            char c = line.charAt(i++);
            if (c != '"') text.append(c);
            else if (i < line.length() && line.charAt(i) == '"') { text.append('"'); i++; }
            else return endQuoted(line, i, text.toString());
        }
        throw new IllegalArgumentException("Unclosed quote");
    }

    private static Field endQuoted(String line, int end, String text) {
        if (end < line.length() && line.charAt(end) != ',') throw new IllegalArgumentException("Text after quote");
        return new Field(text, end + 1);
    }

    private static final class Field {
        final String text;
        final int next;
        Field(String text, int next) { this.text = text; this.next = next; }
    }
}
