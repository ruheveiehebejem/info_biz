package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BonusCalculatorTest {
    private final BonusCalculator calc = new BonusCalculator();

    @Test void negativeSalaryMustBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(-1, 80, 4, 2)));
    }

    @Test void boundaryAtEightyPercent() {
        assertEquals(5_000, calc.calculate(new EmployeePerformance(100_000,79.99,4,2)), 0.01);
        assertEquals(15_000, calc.calculate(new EmployeePerformance(100_000,80.00,4,2)), 0.01);
    }

    @Test void ratingOutsideRangeMustBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000,80,6,2)));
    }

    @Test void negativeYearsMustBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000,80,4,-1)));
    }

    @Test void negativeKpiMustBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000,-0.01,4,2)));
    }

    @Test void kpiAboveHundredMustBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000,100.01,4,2)));
    }

    @Test void ratingFiveAddsFivePercent() {
        assertEquals(10_000, calc.calculate(new EmployeePerformance(100_000,70,5,2)), 0.01);
    }

    @Test void seniorityStartsAfterFiveYears() {
        assertEquals(5_000, calc.calculate(new EmployeePerformance(100_000,70,4,5)), 0.01);
        assertEquals(7_000, calc.calculate(new EmployeePerformance(100_000,70,4,6)), 0.01);
    }

    @Test void zeroSalaryIsValid() {
        assertEquals(0, calc.calculate(new EmployeePerformance(0,80,5,6)), 0.01);
    }

    @Test void variantSixteenCapsBonusAtFiftyThousand() {
        assertEquals(50_000, calc.calculate(new EmployeePerformance(1_000_000,80,5,6)), 0.01);
    }

    @Test void variantSixteenDoesNotChangeValuesBelowCap() {
        assertEquals(22_000, calc.calculate(new EmployeePerformance(100_000,80,5,6)), 0.01);
    }

    @Test void addCompositionTest() {
        assertEquals(5_000, calc.calculate(new EmployeePerformance(100_000,79.99,4,2)), 0.01);
        assertEquals(15_000, calc.calculate(new EmployeePerformance(100_000,80,4,2)), 0.01);
        assertEquals(10_000, calc.calculate(new EmployeePerformance(100_000,79.99,5,2)), 0.01);
        assertEquals(7_000, calc.calculate(new EmployeePerformance(100_000,79.99,4,6)), 0.01);
        assertEquals(22_000, calc.calculate(new EmployeePerformance(100_000,80,5,6)), 0.01);
    }

    @ParameterizedTest
    @CsvSource({
        "79.99, 5000",
        "80.00, 15000",
        "100.00, 15000"
    })
    void kpiBoundaryParameterized(double kpi, double expected) {
        assertEquals(expected, calc.calculate(new EmployeePerformance(100_000,kpi,4,2)), 0.01);
    }
}
