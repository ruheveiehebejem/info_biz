package ru.edu.pr08;

/** Иммутабельная карточка клиента, включая обязательного менеджера. */
public record ClientRecord(String inn, String name, String email, String manager) { }
