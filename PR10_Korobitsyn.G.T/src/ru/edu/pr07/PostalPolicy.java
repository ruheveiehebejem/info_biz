package ru.edu.pr07;

/** Почтовая доставка: вес не более 2 кг. */
public class PostalPolicy implements DeliveryPolicy {
    @Override
    public boolean supports(DeliveryRequest req) {
        return req.type() == DeliveryType.POSTAL && req.weightKg() <= 2.0;
    }

    @Override
    public double calculateCost(DeliveryRequest req) {
        return Math.max(300.0, req.distanceKm() * 20.0);
    }
}
