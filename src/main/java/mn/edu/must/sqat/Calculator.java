package mn.edu.must.sqat;

/**
 * Лаб 15 — Энгийн тооны машин.
 *
 * <p>add, subtract нь эхлэлийн кодонд байсан; multiply, divide-ыг PR #1-ээр нэмэв.</p>
 */
public final class Calculator {

    /** Хоёр тооны нийлбэр. */
    public int add(int a, int b) {
        return a + b;
    }

    /** Хоёр тооны ялгавар. */
    public int subtract(int a, int b) {
        return a - b;
    }

    /**
     * Хоёр тооны үржвэр.
     *
     * @throws ArithmeticException үр дүн int-ийн мужаас хэтэрвэл (чимээгүй overflow-оос сэргийлнэ)
     */
    public int multiply(int a, int b) {
        return Math.multiplyExact(a, b);
    }

    /**
     * Бүхэл тоон хуваалт. Бутархай хэсэг 0 тийш таслагдана: divide(-7, 2) == -3.
     *
     * @throws IllegalArgumentException хуваарь 0 үед
     * @throws ArithmeticException divide(Integer.MIN_VALUE, -1) үед (үр дүн int-д багтахгүй)
     */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("0-д хуваах боломжгүй");
        }
        if (a == Integer.MIN_VALUE && b == -1) {
            throw new ArithmeticException("int overflow: Integer.MIN_VALUE / -1");
        }
        return a / b;
    }

    /**
     * a нь b-ийн хэдэн хувь болохыг буцаана: percentOf(1, 4) == 25.0.
     * Хуваарь 0 үед 0 буцаана.
     */
    public double percentOf(int a, int b) {
        if (b == 0) {
            return 0;
        }
        return a * 100.0 / b;
    }
}
