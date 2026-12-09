package ru.edu.pr12;

public class EmailChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        return r != null
                && r.type() == ChannelType.EMAIL
                && r.recipient() != null
                && !r.recipient().isBlank()
                && r.recipient().contains("@");
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        if (!supports(r)) return new NotificationResult(false, "EMAIL: invalid recipient");
        return new NotificationResult(true, "EMAIL: sent to " + r.recipient());
    }
}
