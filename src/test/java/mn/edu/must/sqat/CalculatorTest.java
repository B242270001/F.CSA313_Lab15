package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculatorTest {

    private final Calculator calc = new Calculator();

    @Test
    @DisplayName("add: эерэг тоонууд")
    void addPositive() {
        assertEquals(5, calc.add(2, 3));
    }

    @Test
    @DisplayName("add: сөрөг тоо")
    void addNegative() {
        assertEquals(-1, calc.add(2, -3));
    }

    @Test
    @DisplayName("subtract: энгийн тохиолдол")
    void subtractBasic() {
        assertEquals(4, calc.subtract(7, 3));
    }

    @Test
    @DisplayName("subtract: үр дүн сөрөг")
    void subtractNegativeResult() {
        assertEquals(-4, calc.subtract(3, 7));
    }

    @Test
    @DisplayName("multiply: эерэг тоонууд")
    void multiplyPositive() {
        assertEquals(12, calc.multiply(3, 4));
    }

    @Test
    @DisplayName("multiply: 0-ээр үржихэд 0")
    void multiplyByZero() {
        assertEquals(0, calc.multiply(0, 9));
        assertEquals(0, calc.multiply(9, 0));
    }

    @Test
    @DisplayName("multiply: сөрөг тоо")
    void multiplyNegative() {
        assertEquals(-12, calc.multiply(-3, 4));
        assertEquals(12, calc.multiply(-3, -4));
    }

    @Test
    @DisplayName("multiply: int-ийн хязгаарт яг багтах үр дүн (BVA)")
    void multiplyAtIntBoundary() {
        assertEquals(Integer.MAX_VALUE, calc.multiply(Integer.MAX_VALUE, 1));
        assertEquals(Integer.MIN_VALUE, calc.multiply(Integer.MIN_VALUE, 1));
    }

    @Test
    @DisplayName("multiply: int-ээс хэтрэх үед ArithmeticException (BVA)")
    void multiplyOverflowThrows() {
        assertThrows(ArithmeticException.class, () -> calc.multiply(Integer.MAX_VALUE, 2));
    }

    @Test
    @DisplayName("divide: үлдэгдэлгүй хуваалт")
    void divideExact() {
        assertEquals(5, calc.divide(10, 2));
    }

    @Test
    @DisplayName("divide: бутархай хэсэг 0 тийш таслагдана")
    void divideTruncatesTowardZero() {
        assertEquals(3, calc.divide(7, 2));
        assertEquals(-3, calc.divide(-7, 2));
        assertEquals(-3, calc.divide(7, -2));
    }

    @Test
    @DisplayName("divide: 0-д хуваахад IllegalArgumentException")
    void divideByZeroThrows() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> calc.divide(5, 0));
        assertEquals("0-д хуваах боломжгүй", ex.getMessage());
    }

    @Test
    @DisplayName("divide: Integer.MIN_VALUE / -1 үед ArithmeticException (BVA)")
    void divideMinValueByMinusOneThrows() {
        assertThrows(ArithmeticException.class, () -> calc.divide(Integer.MIN_VALUE, -1));
        assertEquals(Integer.MIN_VALUE, calc.divide(Integer.MIN_VALUE, 1));
    }

    @Test
    @DisplayName("percentOf: энгийн хувь")
    void percentOfBasic() {
        assertEquals(25.0, calc.percentOf(1, 4), 1e-9);
        assertEquals(150.0, calc.percentOf(3, 2), 1e-9);
    }

    @Test
    @DisplayName("percentOf: сөрөг тоо")
    void percentOfNegative() {
        assertEquals(-50.0, calc.percentOf(-1, 2), 1e-9);
    }

    @Test
    @DisplayName("percentOf: хуваарь 0 үед 0 буцаана")
    void percentOfZeroDenominatorReturnsZero() {
        assertEquals(0.0, calc.percentOf(5, 0), 1e-9);
    }
}
