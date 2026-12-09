package ru.edu.pr11;

/** Расчёт премии сотрудника по правилам практической работы №14. */
public class BonusCalculator {
    private static final double BASE_RATE = 0.05;
    private static final double HIGH_KPI_RATE = 0.15;
    private static final double RATING_BONUS = 0.05;
    private static final double SENIORITY_BONUS = 0.02;
    private static final double MAX_BONUS = 50_000.0; // Вариант 16

    public double calculate(EmployeePerformance p) {
        if (p == null) {
            throw new IllegalArgumentException("EmployeePerformance must not be null");
        }
        if (!Double.isFinite(p.salary()) || p.salary() < 0) {
            throw new IllegalArgumentException("salary must be finite and >= 0");
        }
        if (!Double.isFinite(p.kpiPercent()) || p.kpiPercent() < 0 || p.kpiPercent() > 100) {
            throw new IllegalArgumentException("kpiPercent must be in [0, 100]");
        }
        if (p.rating() < 1 || p.rating() > 5) {
            throw new IllegalArgumentException("rating must be in [1, 5]");
        }
        if (p.years() < 0) {
            throw new IllegalArgumentException("years must be >= 0");
        }

        double rate = p.kpiPercent() >= 80.0 ? HIGH_KPI_RATE : BASE_RATE;
        if (p.rating() == 5) rate += RATING_BONUS;
        if (p.years() > 5) rate += SENIORITY_BONUS;

        double rawBonus = p.salary() * rate;
        return Math.min(rawBonus, MAX_BONUS);
    }

    private static boolean close(double actual, double expected) {
        return Math.abs(actual - expected) < 0.01;
    }
}
