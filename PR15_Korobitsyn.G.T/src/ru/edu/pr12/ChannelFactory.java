package ru.edu.pr12;

/** Фабрика отвечает только за создание канала; отправку выполняет сам канал. */
public class ChannelFactory {
    public NotificationChannel get(ChannelType t) {
        if (t == null) throw new IllegalArgumentException("ChannelType must not be null");
        return switch (t) {
            case EMAIL -> new EmailChannel();
            case SMS -> new SmsChannel();
            case INTERNAL -> new InternalChannel();
            case MATRIX -> new MatrixChannel();
        };
    }
}
