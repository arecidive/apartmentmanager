package com.apartmentmanager.models;

import com.apartmentmanager.dao.ApartmentDAO;
import com.apartmentmanager.dao.PaymentDAO;
import com.apartmentmanager.dao.RentalDAO;
import com.apartmentmanager.dao.UserDAO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Основной класс управления приложением
public class ApartmentManager {
    // Поля класса
    private static ApartmentManager instance;            // Единственный экземпляр менеджера
    
    private final ApartmentDAO apartmentDAO;
    private final RentalDAO rentalDAO;
    private final PaymentDAO paymentDAO;
    private final UserDAO userDAO;

    private User currentUser;                            // Текущий пользователь
    private ApartmentFilter currentFilter;               // Текущий фильтр

    // Создает объект менеджера и инициализирует DAOs
    private ApartmentManager() {
        this.apartmentDAO = new ApartmentDAO();
        this.rentalDAO = new RentalDAO();
        this.paymentDAO = new PaymentDAO();
        this.userDAO = new UserDAO();
        this.currentFilter = new ApartmentFilter();
    }

    // Возвращает единственный экземпляр класса
    public static ApartmentManager getInstance() {
        if (instance == null) {
            instance = new ApartmentManager();
        }
        return instance;
    }

    // Возвращает список всех квартир
    public List<Apartment> getAllApartments() {
        return apartmentDAO.getAll();
    }

    // Возвращает список квартир, отфильтрованных по текущему фильтру
    public List<Apartment> getFilteredApartments() {
        List<Apartment> filtered = new ArrayList<>();
        List<Apartment> allApartments = getAllApartments();

        // Проверяет каждую квартиру на соответствие фильтру
        for (Apartment apartment : allApartments) {
            if (currentFilter.matches(apartment, this)) {
                filtered.add(apartment);
            }
        }

        return filtered;
    }

    // Проверяет, доступна ли квартира на указанный период
    public boolean isApartmentAvailable(Apartment apartment, LocalDate startDate, LocalDate endDate) {
        if (apartment == null || startDate == null || endDate == null) {
            return false;
        }

        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            return false;
        }

        // Проверяет все аренды этой квартиры на пересечение с указанным периодом
        List<Rental> apartmentRentals = getApartmentRentals(apartment);
        for (Rental rental : apartmentRentals) {
            if (rental.overlaps(startDate, endDate)) {
                return false; // Квартира занята в этот период
            }
        }

        return true; // Квартира свободна
    }

    // Возвращает список аренд для указанной квартиры
    public List<Rental> getApartmentRentals(Apartment apartment) {
        List<Rental> apartmentRentals = new ArrayList<>();
        if (apartment == null) {
            return apartmentRentals;
        }

        // Ищет аренды квартиры
        List<Rental> allRentals = rentalDAO.getAll();
        for (Rental rental : allRentals) {
            if (rental.getApartment().getId() == apartment.getId()) {
                apartmentRentals.add(rental);
            }
        }

        return apartmentRentals;
    }

    // Создает аренду квартиры (без оплаты)
    public Rental createRental(Apartment apartment, User user, LocalDate startDate, LocalDate endDate) {
        // Проверяет условия
        if (apartment == null) {
            throw new IllegalArgumentException("Квартира не может быть null");
        }

        if (user == null) {
            throw new IllegalArgumentException("Пользователь не может быть null");
        }

        if (startDate == null) {
            throw new IllegalArgumentException("Дата начала аренды не может быть null");
        }

        if (endDate == null) {
            throw new IllegalArgumentException("Дата окончания аренды не может быть null");
        }

        Rental.validateNewBookingDates(startDate, endDate);

        // Проверяет доступность квартиры на указанный период
        if (!isApartmentAvailable(apartment, startDate, endDate)) {
            throw new IllegalStateException("Квартира занята на указанный период");
        }

        // Гарантирует, что пользователь существует в БД (иначе FK user_id не пройдет).
        User persistedUser = user;
        if (user.getId() <= 0) {
            User existingUser = userDAO.getByEmail(user.getEmail());
            persistedUser = existingUser != null ? existingUser : userDAO.save(user);
        }

        // Создает аренду
        Rental rental = new Rental(0, apartment, persistedUser, startDate, endDate);
        return rentalDAO.save(rental);
    }

    // Подтверждает оплату аренды
    public void confirmPayment(Rental rental) {
        if (rental == null) {
            return;
        }

        Payment payment = new Payment(rental.getId(), rental.getTotalPrice(), "COMPLETED");
        paymentDAO.save(payment);
        rental.setPaid(true);
    }

    // Отменяет аренду квартиры
    public boolean cancelRental(Rental rental) {
        if (rental == null) {
            return false;
        }
        return rentalDAO.delete(rental.getId());
    }

    // Возвращает список аренд для указанного пользователя
    public List<Rental> getUserRentals(User user) {
        List<Rental> userRentals = new ArrayList<>();
        if (user == null) {
            return userRentals;
        }

        List<Rental> allRentals = rentalDAO.getAll();
        for (Rental rental : allRentals) {
            if (rental.getUser().getId() == user.getId()) {
                userRentals.add(rental);
            }
        }

        return userRentals;
    }

    // Возвращает список аренд для текущего пользователя
    public List<Rental> getUserRentals() {
        if (currentUser == null) {
            return new ArrayList<>();
        }
        return getUserRentals(currentUser);
    }

    // Возвращает текущего пользователя
    public User getCurrentUser() {
        return currentUser;
    }

    // Устанавливает текущего пользователя
    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    // Вход в систему: ищет пользователя по email/паролю и сохраняет его как текущего.
    public User login(String email, String password) {
        User user = userDAO.getByEmailAndPassword(email, password);
        if (user != null) {
            this.currentUser = user;
        }
        return user;
    }

    // Нужен для защиты от бронирования "чужой" почтой без авторизации.
    public boolean isUserEmailRegistered(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return userDAO.getByEmail(email.trim()) != null;
    }

    // Выход из аккаунта (очистка сессии в памяти приложения).
    public void logout() {
        this.currentUser = null;
    }

    // Возвращает текущий фильтр
    public ApartmentFilter getCurrentFilter() {
        return currentFilter;
    }

    // Устанавливает текущий фильтр
    public void setCurrentFilter(ApartmentFilter currentFilter) {
        this.currentFilter = currentFilter;
    }
}
