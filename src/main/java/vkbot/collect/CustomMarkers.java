package vkbot.collect;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Дополнительные метки, которые администратор вводит в интерфейсе обычным текстом (не регулярными выражениями).
 *
 * <p>Каждая метка — слово или фраза. Сравнение без учёта регистра; между словами фразы может стоять
 * пробел, «_», «-», «:» и т.п.; метка не должна быть частью другого слова.
 * Например, метка «доп. задание» найдёт «Доп задание», «[ДОП_ЗАДАНИЕ]», «#доп-задание».
 */
public final class CustomMarkers {

    public static final int MAX_COUNT = 30;
    public static final int MAX_LENGTH = 60;

    private CustomMarkers() {
    }

    /** Почистить список: пустые и дубли убрать, длину проверить. */
    public static List<String> clean(List<String> raw) {
        List<String> out = new ArrayList<>();
        for (String s : raw) {
            String v = s == null ? "" : s.trim().replaceAll("\\s+", " ");
            if (v.isEmpty()) {
                continue;
            }
            if (v.length() > MAX_LENGTH) {
                throw new IllegalArgumentException("Метка слишком длинная (больше " + MAX_LENGTH + " символов): " + v);
            }
            if (words(v).isEmpty()) {
                throw new IllegalArgumentException("В метке «" + v + "» нет ни букв, ни цифр");
            }
            if (out.stream().noneMatch(x -> x.equalsIgnoreCase(v))) {
                out.add(v);
            }
        }
        if (out.size() > MAX_COUNT) {
            throw new IllegalArgumentException("Слишком много меток (больше " + MAX_COUNT + ")");
        }
        return out;
    }

    /** Регулярное выражение для одной метки-фразы. */
    static String toRegex(String phrase) {
        List<String> w = words(phrase);
        StringBuilder sb = new StringBuilder("(?<![\\p{L}\\d])");
        for (int i = 0; i < w.size(); i++) {
            if (i > 0) {
                sb.append("[^\\p{L}\\d\\n]{1,5}");
            }
            sb.append(Pattern.quote(w.get(i)));
        }
        return sb.append("(?![\\p{L}\\d])").toString();
    }

    /** Встроенный шаблон + дополнительные метки, объединённые через «или». */
    public static String combine(String baseRegex, List<String> extra) {
        StringBuilder sb = new StringBuilder("(?:").append(baseRegex).append(")");
        for (String p : extra) {
            sb.append("|(?:").append(toRegex(p)).append(")");
        }
        return sb.toString();
    }

    private static List<String> words(String phrase) {
        List<String> out = new ArrayList<>();
        for (String part : phrase.split("[^\\p{L}\\d]+")) {
            if (!part.isEmpty()) {
                out.add(part);
            }
        }
        return out;
    }
}
