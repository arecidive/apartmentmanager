package com.apartmentmanager.controllers;

import com.apartmentmanager.models.Apartment;
import com.apartmentmanager.models.ApartmentFilter;
import com.apartmentmanager.models.ApartmentManager;
import com.apartmentmanager.models.Rental;
import com.apartmentmanager.models.User;

import java.time.LocalDate;
import java.util.List;

// Класс для тестирования всех контроллеров
public class ControllersTest {
    private static final ApartmentManager manager = ApartmentManager.getInstance();

    // Запускает тесты
    public static void main(String[] args) {
        System.out.println("Запуск тестов контроллеров...\n");
        manager.logout();
        testMainControllerLogic();
        testApartmentDetailControllerLogic();
        testReservationFormControllerLogic();
        testPaymentControllerLogic();
        testProfileControllerLogic();
        System.out.println("\nВсе тесты контроллеров успешно пройдены.");
    }

    // Тестирует логику MainController
    private static void testMainControllerLogic() {
        System.out.println("Тестирование MainController...");

        // Тест: создание фильтра с валидными данными
        ApartmentFilter filter = new ApartmentFilter();
        filter.setMinPrice(2000);
        filter.setMaxPrice(5000);
        filter.setMinArea(40.0);
        filter.setMaxArea(80.0);
        filter.setMinRooms(2);
        filter.setMaxRooms(4);
        filter.setMinFloor(1);
        filter.setMaxFloor(10);
        
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.plusDays(1);
        LocalDate endDate = today.plusDays(10);
        filter.setFilterStartDate(startDate);
        filter.setFilterEndDate(endDate);
        
        manager.setCurrentFilter(filter);
        List<Apartment> filtered = manager.getFilteredApartments();
        assert filtered != null : "Ошибка: список отфильтрованных квартир не должен быть null";

        // Тест: сброс фильтра
        ApartmentFilter emptyFilter = new ApartmentFilter();
        manager.setCurrentFilter(emptyFilter);
        assert !manager.getFilteredApartments().isEmpty() : "Ошибка: после сброса фильтра должны быть все квартиры";

        System.out.println("  ✓ MainController: все тесты пройдены\n");
    }

    // Тестирует логику ApartmentDetailController
    private static void testApartmentDetailControllerLogic() {
        System.out.println("Тестирование ApartmentDetailController...");

        Apartment apartment = getFirstApartment();
        assert apartment != null : "Ошибка: должна быть хотя бы одна квартира";

        // Тест: проверка доступности квартиры
        LocalDate[] period = findAvailablePeriod(apartment, 121, 4);
        LocalDate startDate = period[0];
        LocalDate endDate = period[1];

        assert manager.isApartmentAvailable(apartment, startDate, endDate)
                : "Ошибка: квартира должна быть доступна";

        // Тест: создание аренды делает квартиру недоступной
        User user = createUniqueUser("detail");
        manager.setCurrentUser(user);
        Rental rental = manager.createRental(apartment, user, startDate, endDate);
        assert rental != null : "Ошибка: аренда должна быть создана";

        boolean availableAfter = manager.isApartmentAvailable(apartment, startDate, endDate);
        assert !availableAfter : "Ошибка: квартира не должна быть доступна после создания аренды";

        // Тест: проверка расчета стоимости
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        int expectedPrice = apartment.getPricePerDay() * (int) days;
        assert rental.getTotalPrice() == expectedPrice : "Ошибка: стоимость аренды должна быть рассчитана правильно";

        // Очистка
        manager.cancelRental(rental);

        System.out.println("  ✓ ApartmentDetailController: все тесты пройдены\n");
    }

    // Тестирует логику ReservationFormController
    private static void testReservationFormControllerLogic() {
        System.out.println("Тестирование ReservationFormController...");

        String uniqueEmail = uniqueEmail("reservation");
        String uniquePhone = uniquePhone();
        String password = "safePass123";

        // Тест: создание пользователя с паролем
        try {
            User user = new User("Иван Иванов", uniquePhone, uniqueEmail, password);
            manager.setCurrentUser(user);
            assert manager.getCurrentUser() != null : "Ошибка: пользователь должен быть установлен";
            assert manager.getCurrentUser().getName().equals("Иван Иванов") : "Ошибка: имя пользователя не совпадает";
            assert manager.getCurrentUser().getPassword().equals(password) : "Ошибка: пароль пользователя не установлен";
        } catch (IllegalArgumentException e) {
            assert false : "Ошибка: валидный пользователь не должен вызывать исключение";
        }

        // Тест: валидация пользователя (имя слишком короткое)
        try {
            new User("А", uniquePhone(), uniqueEmail("short-name"), "password123");
            assert false : "Ошибка: должно быть исключение для слишком короткого имени";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("от 2 до 100") : "Ошибка: неправильное сообщение об ошибке";
        }

        // Тест: валидация пользователя (неверный email)
        try {
            new User("Иван Иванов", uniquePhone(), "invalidemail", "password123");
            assert false : "Ошибка: должно быть исключение для email без @";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("@") : "Ошибка: неправильное сообщение об ошибке";
        }

        // Тест: валидация пользователя (неверный телефон)
        try {
            new User("Иван Иванов", "+8 (999) 123-45-67", uniqueEmail("bad-phone"), "password123");
            assert false : "Ошибка: должно быть исключение для телефона, не начинающегося с 7";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("начинаться с 7") : "Ошибка: неправильное сообщение об ошибке";
        }

        // Тест: валидация пароля
        try {
            new User("Иван Иванов", uniquePhone(), uniqueEmail("bad-pass"), "123");
            assert false : "Ошибка: должно быть исключение для короткого пароля";
        } catch (IllegalArgumentException e) {
            assert e.getMessage().contains("минимум 6") : "Ошибка: неправильное сообщение об ошибке для пароля";
        }

        // Тест: проверка регистрации email (логика блокировки бронирования чужого email)
        // Пользователь считается зарегистрированным только после фактического сохранения в БД.
        User persisted = createUniqueUser("reservation-persisted");
        Apartment apartmentForPersist = getFirstApartment();
        assert apartmentForPersist != null : "Ошибка: должна быть хотя бы одна квартира для теста регистрации email";
        LocalDate[] persistPeriod = findAvailablePeriod(apartmentForPersist, 60, 3);
        LocalDate persistStart = persistPeriod[0];
        LocalDate persistEnd = persistPeriod[1];
        Rental persistRental = manager.createRental(apartmentForPersist, persisted, persistStart, persistEnd);

        assert manager.isUserEmailRegistered(persisted.getEmail())
                : "Ошибка: email сохраненного пользователя должен считаться зарегистрированным";
        assert !manager.isUserEmailRegistered(uniqueEmail("missing"))
                : "Ошибка: несуществующий email не должен считаться зарегистрированным";

        manager.cancelRental(persistRental);

        System.out.println("  ✓ ReservationFormController: все тесты пройдены\n");
    }

    // Тестирует логику PaymentController
    private static void testPaymentControllerLogic() {
        System.out.println("Тестирование PaymentController...");

        User user = createUniqueUser("payment");
        manager.setCurrentUser(user);

        // Тест: создание аренды (с авто-подбором свободной квартиры и периода)
        Rental rental = createRentalWithRetry(user);
        assert rental != null : "Ошибка: аренда должна быть создана";
        assert !rental.isPaid() : "Ошибка: аренда не должна быть оплачена сразу";

        // Тест: подтверждение оплаты
        manager.confirmPayment(rental);
        assert rental.isPaid() : "Ошибка: аренда должна быть оплачена после подтверждения";

        // Тест: проверка, что аренда в списке пользователя (сравнение по id, а не по ссылке на объект)
        boolean rentalFoundById = manager.getUserRentals(user).stream()
                .anyMatch(r -> r.getId() == rental.getId());
        assert rentalFoundById : "Ошибка: аренда должна быть в списке пользователя";

        // Тест: авторизация по email+паролю после "перезапуска"
        manager.logout();
        User loggedIn = manager.login(user.getEmail(), user.getPassword());
        assert loggedIn != null : "Ошибка: пользователь должен войти по email и паролю";
        assert loggedIn.getEmail().equals(user.getEmail()) : "Ошибка: вошел не тот пользователь";

        // Очистка
        manager.cancelRental(rental);

        System.out.println("  ✓ PaymentController: все тесты пройдены\n");
    }

    // Тестирует логику ProfileController
    private static void testProfileControllerLogic() {
        System.out.println("Тестирование ProfileController...");

        User user = createUniqueUser("profile");
        manager.setCurrentUser(user);

        // Тест: получение списка аренд
        assert manager.getUserRentals(user) != null : "Ошибка: список аренд не должен быть null";

        // Тест: создание аренды и проверка, что она появляется в списке
        Apartment apartment = getFirstApartment();
        assert apartment != null : "Ошибка: должна быть хотя бы одна квартира";

        LocalDate[] profilePeriod = findAvailablePeriod(apartment, 320, 5);
        LocalDate startDate = profilePeriod[0];
        LocalDate endDate = profilePeriod[1];

        int initialCount = manager.getUserRentals(user).size();

        Rental rental = manager.createRental(apartment, user, startDate, endDate);
        assert rental != null : "Ошибка: аренда должна быть создана";

        int afterCreateCount = manager.getUserRentals(user).size();
        assert afterCreateCount == initialCount + 1 : "Ошибка: количество аренд должно увеличиться на 1";

        // Тест: отмена аренды
        boolean cancelled = manager.cancelRental(rental);
        assert cancelled : "Ошибка: аренда должна быть отменена";

        int afterCancelCount = manager.getUserRentals(user).size();
        assert afterCancelCount == initialCount : "Ошибка: количество аренд должно вернуться к исходному";

        // Тест: logout/login для сценария личного кабинета
        manager.logout();
        assert manager.getCurrentUser() == null : "Ошибка: logout должен очищать текущего пользователя";
        assert manager.getUserRentals().isEmpty()
                : "Ошибка: без текущего пользователя список аренд должен быть пустым";

        User afterLogin = manager.login(user.getEmail(), user.getPassword());
        assert afterLogin != null : "Ошибка: login должен восстановить доступ к личному кабинету";
        assert manager.getCurrentUser() != null : "Ошибка: после login текущий пользователь должен быть установлен";

        System.out.println("  ✓ ProfileController: все тесты пройдены");
    }

    private static Apartment getFirstApartment() {
        List<Apartment> apartments = manager.getAllApartments();
        return apartments.isEmpty() ? null : apartments.getFirst();
    }

    private static User createUniqueUser(String prefix) {
        String email = uniqueEmail(prefix);
        String phone = uniquePhone();
        String password = "pass" + Math.abs(email.hashCode());
        return manager.login(email, password) != null
                ? manager.login(email, password)
                : new User("Тест " + prefix, phone, email, password);
    }

    private static String uniqueEmail(String prefix) {
        return prefix + "_" + System.nanoTime() + "@example.com";
    }

    private static String uniquePhone() {
        long suffix = Math.abs(System.nanoTime()) % 1_000_000_0000L;
        return "7" + String.format("%010d", suffix);
    }

    private static LocalDate[] findAvailablePeriod(Apartment apartment, int startOffsetDays, int durationDays) {
        LocalDate base = LocalDate.now().plusDays(startOffsetDays);
        int maxShiftDays = 25;
        for (int shift = 0; shift <= maxShiftDays; shift++) {
            LocalDate start = base.plusDays(shift);
            LocalDate end = start.plusDays(durationDays);
            if (manager.isApartmentAvailable(apartment, start, end)) {
                return new LocalDate[]{start, end};
            }
        }
        throw new IllegalStateException("Не удалось подобрать свободный период для теста");
    }

    private static Rental createRentalWithRetry(User user) {
        List<Apartment> apartments = manager.getAllApartments();
        for (Apartment apartment : apartments) {
            LocalDate base = LocalDate.now().plusDays(220);
            for (int shift = 0; shift <= 60; shift++) {
                LocalDate start = base.plusDays(shift);
                LocalDate end = start.plusDays(5);
                if (!manager.isApartmentAvailable(apartment, start, end)) {
                    continue;
                }
                try {
                    return manager.createRental(apartment, user, start, end);
                } catch (IllegalStateException ignored) {
                    // Период мог стать занятым между проверкой и созданием, пробуем следующий.
                }
            }
        }
        throw new IllegalStateException("Не удалось создать тестовую аренду: не найден свободный период");
    }
}
