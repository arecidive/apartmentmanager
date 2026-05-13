package com.apartmentmanager.models;

import java.time.LocalDate;
import java.util.List;

// Класс для тестирования всех моделей
public class ModelsTest {
    // Запускает тесты
    public static void main(String[] args) {
        System.out.println("Запуск тестов моделей...\n");
        testUser();
        testApartment();
        testRental();
        testPayment();
        testApartmentFilter();
        testApartmentManager();
        System.out.println("\nВсе тесты моделей успешно пройдены.");
    }

    private static void testUser() {
        System.out.println("Тестирование User...");

        User user = new User("Иван Иванов", "+7 (999) 123-45-67", "ivan@example.com", "secret123");
        assert user.getName().equals("Иван Иванов") : "Ошибка: имя пользователя не совпадает";
        assert user.getPhone().equals("+7 (999) 123-45-67") : "Ошибка: телефон пользователя не совпадает";
        assert user.getEmail().equals("ivan@example.com") : "Ошибка: email пользователя не совпадает";
        assert user.getPassword().equals("secret123") : "Ошибка: пароль пользователя не совпадает";

        try {
            new User("", "+7 (999) 123-45-67", "ivan@example.com", "secret123");
            assert false : "Ошибка: должно быть исключение для пустого имени";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("Имя") : "Ошибка: неправильное сообщение об ошибке";
        }

        try {
            new User("Иван Иванов", "+8 (999) 123-45-67", "ivan@example.com", "secret123");
            assert false : "Ошибка: должно быть исключение для телефона, не начинающегося с 7";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("начинаться с 7") : "Ошибка: неправильное сообщение об ошибке";
        }

        try {
            new User("Иван Иванов", "+7 (999) 123-45-67", "ivan@example.com", "123");
            assert false : "Ошибка: должно быть исключение для короткого пароля";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("минимум 6") : "Ошибка: неправильное сообщение об ошибке для пароля";
        }

        user.setPassword("newPassword123");
        assert user.getPassword().equals("newPassword123") : "Ошибка: пароль должен обновляться";

        System.out.println("  ✓ User: все тесты пройдены\n");
    }

    private static void testApartment() {
        System.out.println("Тестирование Apartment...");

        Apartment apartment = new Apartment(
                "ул. Тестовая, д. 1",
                "plan.jpg",
                5000,
                50.5,
                2,
                5,
                "Тестовое описание",
                "Владелец",
                "+7 (999) 111-11-11",
                "owner@example.com"
        );

        assert apartment.getAddress().equals("ул. Тестовая, д. 1") : "Ошибка: адрес не совпадает";
        assert apartment.getPricePerDay() == 5000 : "Ошибка: цена за день не совпадает";
        assert apartment.getOwnerEmail().equals("owner@example.com") : "Ошибка: email владельца не совпадает";

        System.out.println("  ✓ Apartment: все тесты пройдены\n");
    }

    private static void testRental() {
        System.out.println("Тестирование Rental...");

        User user = new User("Тест", "+7 (999) 111-11-11", "test@example.com", "test12345");
        Apartment apartment = new Apartment(
                "ул. Тестовая, д. 1",
                "plan.jpg",
                1000,
                50.0,
                2,
                5,
                "Описание",
                "Владелец",
                "+7 (999) 222-22-22",
                "owner@example.com"
        );

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.plusDays(1);
        LocalDate endDate = today.plusDays(5);

        Rental rental = new Rental(apartment, user, startDate, endDate);
        assert rental.getDaysCount() == 4 : "Ошибка: количество дней не совпадает (ожидалось 4)";
        assert rental.getTotalPrice() == 4000 : "Ошибка: общая стоимость не совпадает (1000 * 4 = 4000)";
        assert !rental.isPaid() : "Ошибка: статус оплаты должен быть false";

        rental.setPaid(true);
        assert rental.isPaid() : "Ошибка: статус оплаты должен быть true";

        assert rental.overlaps(today.plusDays(3), today.plusDays(7)) : "Ошибка: периоды должны пересекаться";
        assert !rental.overlaps(today.plusDays(10), today.plusDays(15)) : "Ошибка: периоды не должны пересекаться";

        try {
            new Rental(apartment, user, endDate, startDate);
            assert false : "Ошибка: должно быть исключение для неправильного порядка дат";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("Дата окончания") : "Ошибка: неправильное сообщение об ошибке";
        }

        try {
            Rental.validateNewBookingDates(today.plusYears(2), today.plusYears(2).plusDays(1));
            assert false : "Ошибка: должно быть исключение для даты слишком далеко в будущем";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("позже") : "Ошибка: неправильное сообщение об ошибке";
        }

        System.out.println("  ✓ Rental: все тесты пройдены\n");
    }

    private static void testPayment() {
        System.out.println("Тестирование Payment...");

        Payment payment = new Payment(15, 7800, "PENDING");
        assert payment.getBookingId() == 15 : "Ошибка: bookingId не совпадает";
        assert payment.getAmount() == 7800 : "Ошибка: сумма оплаты не совпадает";
        assert payment.getStatus().equals("PENDING") : "Ошибка: статус оплаты не совпадает";
        assert payment.getPaymentDate() != null : "Ошибка: paymentDate должен быть установлен";

        payment.setStatus("COMPLETED");
        assert payment.getStatus().equals("COMPLETED") : "Ошибка: статус должен обновляться";

        System.out.println("  ✓ Payment: все тесты пройдены\n");
    }

    private static void testApartmentFilter() {
        System.out.println("Тестирование ApartmentFilter...");

        ApartmentManager manager = ApartmentManager.getInstance();
        Apartment testApartment = new Apartment(
                "ул. Тестовая, д. 1",
                "plan.jpg",
                3000,
                50.0,
                2,
                5,
                "Описание",
                "Владелец",
                "+7 (999) 111-11-11",
                "owner@example.com"
        );

        ApartmentFilter filter = new ApartmentFilter();
        assert filter.matches(testApartment, manager) : "Ошибка: пустой фильтр должен пропускать все квартиры";

        filter.setMinPrice(2000);
        filter.setMaxPrice(4000);
        filter.setMinArea(40.0);
        filter.setMaxArea(60.0);
        filter.setMinRooms(1);
        filter.setMaxRooms(3);
        filter.setMinFloor(1);
        filter.setMaxFloor(10);
        assert filter.matches(testApartment, manager) : "Ошибка: квартира должна соответствовать всем фильтрам";

        try {
            filter.setMaxPrice(2_000_000);
            assert false : "Ошибка: должно быть исключение для цены больше максимума";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("больше") : "Ошибка: неправильное сообщение об ошибке";
        }

        System.out.println("  ✓ ApartmentFilter: все тесты пройдены\n");
    }

    private static void testApartmentManager() {
        System.out.println("Тестирование ApartmentManager...");

        ApartmentManager manager = ApartmentManager.getInstance();
        manager.setCurrentFilter(new ApartmentFilter());

        List<Apartment> apartments = manager.getFilteredApartments();
        assert apartments != null : "Ошибка: список квартир не должен быть null";
        assert !apartments.isEmpty() : "Ошибка: должна быть хотя бы одна квартира";

        Apartment found = apartments.getFirst();
        String userEmail = uniqueEmail();
        User user = new User("Тестовый пользователь", "+7 (999) 111-11-11", userEmail, "testPass123");
        manager.setCurrentUser(user);
        assert manager.getCurrentUser().equals(user) : "Ошибка: текущий пользователь не установлен";

        LocalDate[] availablePeriod = findAvailablePeriod(manager, found);
        Rental rental = manager.createRental(found, user, availablePeriod[0], availablePeriod[1]);
        assert rental != null : "Ошибка: аренда должна быть создана";
        assert !manager.isApartmentAvailable(found, availablePeriod[0], availablePeriod[1])
                : "Ошибка: квартира должна быть недоступна после создания аренды";

        manager.confirmPayment(rental);
        assert rental.isPaid() : "Ошибка: статус оплаты должен быть true после подтверждения";

        assert manager.isUserEmailRegistered(userEmail) : "Ошибка: email пользователя должен считаться зарегистрированным";
        manager.logout();
        assert manager.getCurrentUser() == null : "Ошибка: logout должен очищать текущего пользователя";
        User loggedIn = manager.login(userEmail, "testPass123");
        assert loggedIn != null : "Ошибка: login должен находить пользователя по email/паролю";

        boolean cancelled = manager.cancelRental(rental);
        assert cancelled : "Ошибка: аренда должна быть отменена";

        System.out.println("  ✓ ApartmentManager: все тесты пройдены");
    }

    private static String uniqueEmail() {
        return "models" + "_" + System.nanoTime() + "@example.com";
    }

    private static LocalDate[] findAvailablePeriod(ApartmentManager manager, Apartment apartment) {
        LocalDate base = LocalDate.now().plusDays(40);
        for (int shift = 0; shift <= 40; shift++) {
            LocalDate start = base.plusDays(shift);
            LocalDate end = start.plusDays(4);
            if (manager.isApartmentAvailable(apartment, start, end)) {
                return new LocalDate[]{start, end};
            }
        }
        throw new IllegalStateException("Не удалось найти свободный период для модели ApartmentManager");
    }
}
