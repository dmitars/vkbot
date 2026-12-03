package vkbot.collect;

import java.util.regex.Pattern;

/**
 * Правило «бонусных» сообщений.
 *
 * <p>Если в первой строке сообщения встречается метка «Бонусные баллы», то сама эта строка не учитывается,
 * а весь текст после неё считается с множителем (по умолчанию ×2).
 * Метка ищется в любом месте первой строки, без учёта регистра, и может быть окружена чем угодно:
 * «Бонусные баллы: эссе», «[БОНУСНЫЕ БАЛЛЫ]», «(бонусные баллы — 5)», «#бонусные_баллы», «⭐ Бонусный балл».
 * Если в первой строке кроме метки есть другие слова, метка засчитывается, только когда после строки идёт
 * перенос и текст: одна сплошная строка «...получил бонусные баллы за эссе...» бонусной не является.
 * Разметка ответа VK ([id..|Имя], ) и пустые строки в начале сообщения пропускаются.
 */
public final class BonusRule {

    /**
     * «бонусн…» + до 5 небуквенных символов (пробел, _, -, :, …) + «балл…».
     * Слева от «бонусн» не должно быть буквы или цифры (чтобы не ловить части других слов).
     */
    public static final String DEFAULT_MARKER = "(?<![\\p{L}\\d])бонусн\\p{L}*[^\\p{L}\\d\\n]{0,5}балл\\p{L}*";

    private final Pattern marker;
    private final int multiplier;
    private final TextNormalizer normalizer;

    public BonusRule(String markerRegex, int multiplier, TextNormalizer normalizer) {
        this.marker = Pattern.compile(markerRegex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        this.multiplier = multiplier;
        this.normalizer = normalizer;
    }

    /** Результат разбора: бонусное ли сообщение, какой текст считать и с каким весом. */
    public static final class Analysis {
        public final boolean bonus;
        public final String countedText;
        public final int weight;

        Analysis(boolean bonus, String countedText, int weight) {
            this.bonus = bonus;
            this.countedText = countedText;
            this.weight = weight;
        }
    }

    public Analysis analyze(String rawText) {
        FirstLine fl = FirstLine.of(rawText);
        if (fl.isMarker(marker)) {
            // строка с меткой не считается, текст после неё — с множителем (если текста нет — 0 символов)
            return new Analysis(true, normalizer.normalize(fl.rest), multiplier);
        }
        return new Analysis(false, normalizer.normalize(rawText), 1);
    }
}
