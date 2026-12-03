package ru.edu.pr07;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory factory) {
        this.factory = factory;
    }

    public double calculate(DeliveryRequest request) {
        DeliveryPolicy policy = factory.get(request.type());
        if (!policy.supports(request)) {
            throw new IllegalArgumentException("Unsupported delivery");
        }
        return policy.calculateCost(request);
    }

    /**
     * Вариант 16, часть Б: расчёт почтовой доставки через общий сервис.
     * Тип исходного запроса заменяется на POSTAL, остальные параметры сохраняются.
     */
    public static double addPostalCost(DeliveryService service, DeliveryRequest request) {
        DeliveryRequest postalRequest = new DeliveryRequest(
                DeliveryType.POSTAL,
                request.distanceKm(),
                request.weightKg(),
                request.orderAmount()
        );
        return service.calculate(postalRequest);
    }
}
