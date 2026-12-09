package ru.edu.pr11;

/** Неизменяемые показатели сотрудника для расчёта премии. */
public record EmployeePerformance(double salary, double kpiPercent, int rating, int years) {}
