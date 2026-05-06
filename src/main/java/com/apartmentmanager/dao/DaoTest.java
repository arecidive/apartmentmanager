package com.apartmentmanager.dao;

import com.apartmentmanager.models.Apartment;
import com.apartmentmanager.models.Owner;
import com.apartmentmanager.models.Payment;
import com.apartmentmanager.models.Rental;
import com.apartmentmanager.models.User;

import java.time.LocalDate;
import java.util.List;

public class DaoTest {
    private static final UserDAO userDAO = new UserDAO();
    private static final ApartmentDAO apartmentDAO = new ApartmentDAO();
    private static final RentalDAO rentalDAO = new RentalDAO();
    private static final PaymentDAO paymentDAO = new PaymentDAO();
    private static final AmenityDAO amenityDAO = new AmenityDAO();
    private static final OwnerDAO ownerDAO = new OwnerDAO();

    // Запускает все интеграционные проверки DAO слоя
    public static void main(String[] args) {
        System.out.println("Запуск DAO тестов...\n");
        testUserDao();
        testApartmentAndAmenityDao();
        testOwnerDao();
        testRentalAndPaymentDao();
        System.out.println("\nВсе DAO тесты успешно пройдены.");
    }

    // Проверяет базовые сценарии UserDAO: save/get/auth
    private static void testUserDao() {
        System.out.println("Тестирование UserDAO...");

        String email = uniqueEmail("dao-user");
        User user = new User("DAO Пользователь", "79991234567", email, "daoPass123");
        user = userDAO.save(user);

        assert user.getId() > 0 : "Ошибка: после save() у пользователя должен быть id";

        User byEmail = userDAO.getByEmail(email);
        assert byEmail != null : "Ошибка: getByEmail() должен находить пользователя";
        assert byEmail.getEmail().equals(email) : "Ошибка: email найденного пользователя не совпадает";

        User byLogin = userDAO.getByEmailAndPassword(email, "daoPass123");
        assert byLogin != null : "Ошибка: getByEmailAndPassword() должен проходить с корректным паролем";

        User wrongPassword = userDAO.getByEmailAndPassword(email, "wrong-password");
        assert wrongPassword == null : "Ошибка: getByEmailAndPassword() не должен проходить с неверным паролем";

        System.out.println("  ✓ UserDAO: все тесты пройдены\n");
    }

    // Проверяет чтение квартир и удобств
    private static void testApartmentAndAmenityDao() {
        System.out.println("Тестирование ApartmentDAO и AmenityDAO...");

        List<Apartment> apartments = apartmentDAO.getAll();
        assert apartments != null : "Ошибка: getAll() не должен возвращать null";
        assert !apartments.isEmpty() : "Ошибка: в БД должна быть хотя бы одна квартира";

        Apartment first = apartments.getFirst();
        Apartment byId = apartmentDAO.getById(first.getId());
        assert byId != null : "Ошибка: getById() должен находить квартиру";
        assert byId.getId() == first.getId() : "Ошибка: getById() вернул не ту квартиру";

        assert byId.getOwner() != null : "Ошибка: owner должен быть загружен";
        assert byId.getAmenities() != null : "Ошибка: amenities не должен быть null";

        List<com.apartmentmanager.models.Amenity> amenities = amenityDAO.getByApartmentId(first.getId());
        assert amenities != null : "Ошибка: AmenityDAO.getByApartmentId() не должен возвращать null";

        System.out.println("  ✓ ApartmentDAO/AmenityDAO: все тесты пройдены\n");
    }

    // Проверяет сценарии создания и чтения владельца
    private static void testOwnerDao() {
        System.out.println("Тестирование OwnerDAO...");

        Owner owner = new Owner("DAO Владелец", "79990112233", uniqueEmail("dao-owner"));
        owner = ownerDAO.save(owner);
        assert owner.getId() > 0 : "Ошибка: save(owner) должен проставлять id";

        Owner loaded = ownerDAO.getById(owner.getId());
        assert loaded != null : "Ошибка: getById(ownerId) должен находить владельца";
        assert loaded.getEmail().equals(owner.getEmail()) : "Ошибка: email владельца после сохранения не совпадает";

        System.out.println("  ✓ OwnerDAO: все тесты пройдены\n");
    }

    // Проверяет связанный сценарий: бронирование + оплата + удаление брони
    private static void testRentalAndPaymentDao() {
        System.out.println("Тестирование RentalDAO и PaymentDAO...");

        List<Apartment> apartments = apartmentDAO.getAll();
        assert !apartments.isEmpty() : "Ошибка: для теста бронирования нужна хотя бы одна квартира";
        Apartment apartment = apartments.getFirst();

        User user = new User("DAO Бронь", "79993456789", uniqueEmail("dao-rental"), "daoPass777");
        user = userDAO.save(user);
        assert user.getId() > 0 : "Ошибка: тестовый пользователь бронирования должен сохраниться";

        LocalDate[] period = findAvailablePeriod(apartment.getId());
        Rental rental = new Rental(apartment, user, period[0], period[1]);
        rental = rentalDAO.save(rental);
        assert rental.getId() > 0 : "Ошибка: rentalDAO.save() должен проставлять id";

        Payment payment = new Payment(rental.getId(), rental.getTotalPrice(), "COMPLETED");
        payment = paymentDAO.save(payment);
        assert payment.getId() > 0 : "Ошибка: paymentDAO.save() должен проставлять id";
        final int paymentId = payment.getId();

        List<Payment> payments = paymentDAO.getByBookingId(rental.getId());
        assert payments != null : "Ошибка: getByBookingId() не должен возвращать null";
        boolean containsPayment = payments.stream().anyMatch(p -> p.getId() == paymentId);
        assert containsPayment : "Ошибка: сохраненный платеж должен находиться по booking_id";

        boolean deleted = rentalDAO.delete(rental.getId());
        assert deleted : "Ошибка: rentalDAO.delete() должен удалять бронирование";

        System.out.println("  ✓ RentalDAO/PaymentDAO: все тесты пройдены");
    }

    // Подбирает свободный период, чтобы тест не зависел от текущих данных в таблице bookings
    private static LocalDate[] findAvailablePeriod(int apartmentId) {
        LocalDate base = LocalDate.now().plusDays(45);
        List<Rental> existing = rentalDAO.getAll();

        for (int shift = 0; shift <= 60; shift++) {
            LocalDate start = base.plusDays(shift);
            LocalDate end = start.plusDays(4);

            boolean overlap = existing.stream()
                    .filter(r -> r.getApartment().getId() == apartmentId)
                    .anyMatch(r -> r.overlaps(start, end));

            if (!overlap) {
                return new LocalDate[]{start, end};
            }
        }
        throw new IllegalStateException("Не удалось подобрать свободный период для DAO теста");
    }

    // Генерирует уникальный email для тестовых данных
    private static String uniqueEmail(String prefix) {
        return prefix + "_" + System.nanoTime() + "@example.com";
    }
}
