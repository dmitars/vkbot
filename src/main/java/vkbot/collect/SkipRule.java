package vkbot.collect;

import java.util.regex.Pattern;

/**
 * Правило «не считать»: если в первой строке сообщения встречается метка «не считать», сообщение остаётся
 * в активности (число сообщений, обсуждения), но не даёт символов и бонусных баллов.
 * Метка ищется в любом месте первой строки, без учёта регистра, и может быть окружена чем угодно:
 * «не считать», «[НЕ СЧИТАТЬ]», «(не считается)», «#не_считать», «Организационное — не засчитывать».
 * Если в первой строке кроме метки есть другие слова, метка засчитывается, только когда после строки идёт
 * перенос и текст: сплошной текст «Предлагаю не считать выходные…» меткой не является.
 * Разметка ответа VK ([id..|Имя], ) и пустые строки в начале сообщения пропускаются.
 */
public final class SkipRule {

    /**
     * «не» + 1–5 небуквенных символов + «считать / считается / засчитывать / засчитывается».
     * Слева от «не» не должно быть буквы или цифры («мне считать» — не метка); «не считая» — тоже не метка.
     */
    public static final String DEFAULT_MARKER =
            "(?<![\\p{L}\\d])не[^\\p{L}\\d\\n]{1,5}(?:за)?счит(?:ать|ывать|ается|ывается)(?![\\p{L}\\d])";

    private final Pattern marker;

    public SkipRule(String markerRegex) {
        this.marker = Pattern.compile(markerRegex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    public boolean skip(String rawText) {
        return rawText != null && FirstLine.of(rawText).isMarker(marker);
    }

    /** Текст без первой строки с меткой (для показа в списке сообщений). */
    public String stripMarker(String rawText) {
        return rawText == null ? "" : FirstLine.of(rawText).rest;
    }
}
