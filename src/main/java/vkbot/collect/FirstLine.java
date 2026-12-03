package vkbot.collect;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Разбор сообщения на «первую строку» и «остальной текст».
 * Разметка ответа VK в начале ([id123:bp-1_2|Имя], ) и пустые строки перед текстом пропускаются.
 */
final class FirstLine {

    private static final Pattern LEADING_MENTION =
            Pattern.compile("^\\s*(?:\\[(?:id|club|public)\\d+(?::bp-?\\d+_\\d+)?\\|[^\\]]*\\]\\s*,?\\s*)+");

    /** Первая строка без пробелов по краям. */
    final String line;
    /** Всё после первой строки (может быть пустым). */
    final String rest;

    private FirstLine(String line, String rest) {
        this.line = line;
        this.rest = rest;
    }

    static FirstLine of(String rawText) {
        String text = rawText == null ? "" : rawText.replace("\r\n", "\n").replace('\r', '\n');
        Matcher m = LEADING_MENTION.matcher(text);
        String body = m.find() ? text.substring(m.end()) : text;
        body = body.replaceFirst("^\\s+", ""); // пустые строки перед текстом
        int nl = body.indexOf('\n');
        return nl < 0 ? new FirstLine(body.trim(), "") : new FirstLine(body.substring(0, nl).trim(), body.substring(nl + 1));
    }

    /** После первой строки есть ещё текст (абзац). */
    boolean hasParagraphAfter() {
        return !rest.trim().isEmpty();
    }

    private static final Pattern LETTER = Pattern.compile("\\p{L}");

    /**
     * Является ли найденная в первой строке метка именно меткой, а не частью обычного текста.
     * Если в строке кроме метки есть другие слова (метка «окружена текстом»), это считается меткой
     * только когда после первой строки идёт перенос и дальше текст. Если в строке только метка
     * (плюс скобки, знаки, эмодзи, цифры), это метка всегда.
     */
    boolean isMarker(Pattern marker) {
        Matcher m = marker.matcher(line);
        if (!m.find()) {
            return false;
        }
        String outside = line.substring(0, m.start()) + " " + line.substring(m.end());
        boolean surroundedByText = LETTER.matcher(outside).find();
        return !surroundedByText || hasParagraphAfter();
    }
}
