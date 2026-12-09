package ru.edu.pr12;

public class SmsChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        if (r == null || r.type() != ChannelType.SMS || r.recipient() == null) return false;
        String phone = r.recipient();
        if (!phone.startsWith("+") || phone.length() < 11) return false;
        for (int i = 1; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) return false;
        }
        return true;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        if (!supports(r)) return new NotificationResult(false, "SMS: invalid recipient");
        return new NotificationResult(true, "SMS: sent to " + r.recipient());
    }
}
