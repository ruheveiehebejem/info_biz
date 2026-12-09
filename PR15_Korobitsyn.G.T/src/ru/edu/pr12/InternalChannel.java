package ru.edu.pr12;

public class InternalChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        return r != null
                && r.type() == ChannelType.INTERNAL
                && r.recipient() != null
                && !r.recipient().isBlank();
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        if (!supports(r)) return new NotificationResult(false, "INTERNAL: invalid recipient");
        return new NotificationResult(true, "INTERNAL: sent to " + r.recipient());
    }
}
