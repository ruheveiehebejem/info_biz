package ru.edu.pr12;

/**
 * Вариант 16: канал MATRIX.
 * Идентификатор комнаты должен начинаться с '!' или '#'.
 */
public class MatrixChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        if (r == null || r.type() != ChannelType.MATRIX || r.recipient() == null) return false;
        String roomId = r.recipient();
        return !roomId.isBlank() && (roomId.startsWith("!") || roomId.startsWith("#"));
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        if (!supports(r)) return new NotificationResult(false, "MATRIX: invalid room id");
        return new NotificationResult(true, "MATRIX: sent to " + r.recipient());
    }
}
