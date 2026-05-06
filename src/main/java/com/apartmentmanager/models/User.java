package com.apartmentmanager.models;

// Класс, представляющий пользователя приложения
public class User {
    // Константы для ограничений значений
    private static final int MIN_NAME_LENGTH = 2;        // Минимальная длина имени
    private static final int MAX_NAME_LENGTH = 100;      // Максимальная длина имени
    private static final int MIN_EMAIL_LENGTH = 5;        // Минимальная длина email
    private static final int MAX_EMAIL_LENGTH = 255;     // Максимальная длина email
    private static final int RUSSIAN_PHONE_LENGTH = 11;  // Длина российского номера телефона

    // Поля класса
    private int id;                  // ID пользователя в БД
    private final String name;               // Имя пользователя
    private final String phone;              // Номер телефона пользователя
    private final String email;              // Email пользователя
    private String password;                 // Пароль пользователя

    // Создает объект пользователя с указанными данными (с ID)
    public User(int id, String name, String phone, String email, String password) {
        validateName(name);
        validateEmail(email);
        validatePhone(phone);
        validatePassword(password);

        this.id = id;
        this.name = name.trim();
        this.phone = phone.trim();
        this.email = email.trim();
        this.password = password.trim();
    }

    // Вспомогательный конструктор для обратной совместимости старого кода
    public User(int id, String name, String phone, String email) {
        this(id, name, phone, email, "changeme123");
    }

    // Создает объект пользователя с указанными данными (без ID, для новых)
    public User(String name, String phone, String email, String password) {
        this(0, name, phone, email, password);
    }

    // Вспомогательный конструктор для старых тестов/сценариев без явного пароля
    public User(String name, String phone, String email) {
        this(0, name, phone, email, "changeme123");
    }

    // Возвращает ID пользователя
    public int getId() {
        return id;
    }

    // Устанавливает ID пользователя
    public void setId(int id) {
        this.id = id;
    }

    // Возвращает имя пользователя
    public String getName() {
        return name;
    }

    // Возвращает номер телефона пользователя
    public String getPhone() {
        return phone;
    }

    // Возвращает email пользователя
    public String getEmail() {
        return email;
    }

    // Возвращает пароль (в учебном проекте хранится в явном виде)
    public String getPassword() {
        return password;
    }

    // Устанавливает пароль пользователя (с валидацией длины)
    public void setPassword(String password) {
        validatePassword(password);
        this.password = password.trim();
    }

    // Валидирует имя пользователя
    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле 'Имя' обязательно для заполнения");
        }
        String trimmedName = name.trim();
        if (trimmedName.length() < MIN_NAME_LENGTH || trimmedName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Имя должно содержать от " + MIN_NAME_LENGTH + " до " + MAX_NAME_LENGTH + " символов");
        }
    }

    // Валидирует email пользователя
    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле 'Email' обязательно для заполнения");
        }
        String trimmedEmail = email.trim();
        if (trimmedEmail.length() < MIN_EMAIL_LENGTH || trimmedEmail.length() > MAX_EMAIL_LENGTH) {
            throw new IllegalArgumentException("Email должен содержать от " + MIN_EMAIL_LENGTH + " до " + MAX_EMAIL_LENGTH + " символов");
        }
        if (!trimmedEmail.contains("@")) {
            throw new IllegalArgumentException("Email должен содержать символ @");
        }
    }

    // Валидирует телефон пользователя
    private void validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле 'Телефон' обязательно для заполнения");
        }
        String trimmedPhone = phone.trim();

        // Удаляет все нецифровые символы для проверки
        String digitsOnly = trimmedPhone.replaceAll("[^0-9]", "");

        // Проверяет длину (российский номер: 7 + 10 цифр = 11 цифр)
        if (digitsOnly.length() != RUSSIAN_PHONE_LENGTH) {
            throw new IllegalArgumentException("Телефон должен содержать " + RUSSIAN_PHONE_LENGTH + " цифр (российский формат: 7XXXXXXXXXX)");
        }

        // Проверяет, что номер начинается с 7
        if (!digitsOnly.startsWith("7")) {
            throw new IllegalArgumentException("Телефон должен начинаться с 7");
        }
    }

    // Минимальная проверка пароля. Для production лучше использовать хеширование и политику сложности
    private void validatePassword(String password) {
        if (password == null || password.trim().length() < 6) {
            throw new IllegalArgumentException("Пароль должен содержать минимум 6 символов");
        }
    }
}
