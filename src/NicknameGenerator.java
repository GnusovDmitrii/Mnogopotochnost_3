import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class NicknameGenerator {

    // Потокобезопасные счётчики для длин 3, 4 и 5
    private static final AtomicInteger countLength3 = new AtomicInteger(0);
    private static final AtomicInteger countLength4 = new AtomicInteger(0);
    private static final AtomicInteger countLength5 = new AtomicInteger(0);

    /**
     * Генерирует случайный текст заданной длины из набора символов
     */
    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    /**
     * Проверяет, является ли слово палиндромом
     */
    private static boolean isPalindrome(String word) {
        int n = word.length();
        for (int i = 0; i < n / 2; i++) {
            if (word.charAt(i) != word.charAt(n - 1 - i)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Проверяет, состоит ли слово из одной и той же буквы
     */
    private static boolean isSameLetter(String word) {
        char first = word.charAt(0);
        for (int i = 1; i < word.length(); i++) {
            if (word.charAt(i) != first) {
                return false;
            }
        }
        return true;
    }

    /**
     * Проверяет, идут ли буквы в слове по возрастанию (a...a, b...b, c...c)
     */
    private static boolean isAscendingOrder(String word) {
        for (int i = 1; i < word.length(); i++) {
            if (word.charAt(i) < word.charAt(i - 1)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Поток для проверки палиндромов
     */
    private static class PalindromeChecker implements Runnable {
        private final String[] texts;

        public PalindromeChecker(String[] texts) {
            this.texts = texts;
        }

        @Override
        public void run() {
            for (String text : texts) {
                if (isPalindrome(text)) {
                    switch (text.length()) {
                        case 3 -> countLength3.incrementAndGet();
                        case 4 -> countLength4.incrementAndGet();
                        case 5 -> countLength5.incrementAndGet();
                    }
                }
            }
        }
    }

    /**
     * Поток для проверки слов из одинаковых букв
     */
    private static class SameLetterChecker implements Runnable {
        private final String[] texts;

        public SameLetterChecker(String[] texts) {
            this.texts = texts;
        }

        @Override
        public void run() {
            for (String text : texts) {
                if (isSameLetter(text)) {
                    switch (text.length()) {
                        case 3 -> countLength3.incrementAndGet();
                        case 4 -> countLength4.incrementAndGet();
                        case 5 -> countLength5.incrementAndGet();
                    }
                }
            }
        }
    }

    /**
     * Поток для проверки возрастающего порядка букв
     */
    private static class AscendingOrderChecker implements Runnable {
        private final String[] texts;

        public AscendingOrderChecker(String[] texts) {
            this.texts = texts;
        }

        @Override
        public void run() {
            for (String text : texts) {
                if (isAscendingOrder(text)) {
                    switch (text.length()) {
                        case 3 -> countLength3.incrementAndGet();
                        case 4 -> countLength4.incrementAndGet();
                        case 5 -> countLength5.incrementAndGet();
                    }
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // 1. Генерация 100 000 текстов
        Random random = new Random();
        String[] texts = new String[100_000];
        for (int i = 0; i < texts.length; i++) {
            int length = 3 + random.nextInt(3); // длина 3, 4 или 5
            texts[i] = generateText("abc", length);
        }

        // 2. Создание и запуск трёх потоков
        Thread palindromeThread = new Thread(new PalindromeChecker(texts));
        Thread sameLetterThread = new Thread(new SameLetterChecker(texts));
        Thread ascendingOrderThread = new Thread(new AscendingOrderChecker(texts));


        palindromeThread.start();
        sameLetterThread.start();
        ascendingOrderThread.start();


        // 3. Ожидание завершения всех потоков
        palindromeThread.join();
        sameLetterThread.join();
        ascendingOrderThread.join();

        // 4. Вывод результатов
        System.out.println("Красивых слов с длиной 3: " + countLength3.get() + " шт");
        System.out.println("Красивых слов с длиной 4: " + countLength4.get() + " шт");
        System.out.println("Красивых слов с длиной 5: " + countLength5.get() + " шт");
    }
}
