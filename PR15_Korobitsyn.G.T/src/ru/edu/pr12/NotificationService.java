package ru.edu.pr12;

/** Сервис координирует отправку, работая только через общий интерфейс канала. */
public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory f) {
        if (f == null) throw new IllegalArgumentException("ChannelFactory must not be null");
        factory = f;
    }

    public NotificationResult notify(NotificationRequest r) {
        // TODO A1 из методички: общие поля проверяются до выбора канала.
        if (r == null) return new NotificationResult(false, "invalid request");
        if (r.type() == null) return new NotificationResult(false, "invalid type");
        if (r.recipient() == null || r.recipient().isBlank()) {
            return new NotificationResult(false, "invalid recipient");
        }
        if (r.message() == null || r.message().isBlank()) {
            return new NotificationResult(false, "invalid message");
        }

        NotificationChannel channel = factory.get(r.type());
        if (!channel.supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return channel.send(r);
    }
}
