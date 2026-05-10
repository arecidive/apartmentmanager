package com.apartmentmanager.controllers;

import com.apartmentmanager.models.Amenity;
import com.apartmentmanager.models.Apartment;
import com.apartmentmanager.models.ApartmentManager;
import com.apartmentmanager.models.Rental;
import com.apartmentmanager.models.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

// Контроллер детальной страницы квартиры
public class ApartmentDetailController {
    // Поля FXML компонентов
    @FXML
    private Label addressLabel;                     // Метка с адресом квартиры
    @FXML
    private ImageView planImageView;                // Изображение планировки квартиры
    @FXML
    private Label roomsLabel;                       // Метка с количеством комнат
    @FXML
    private Label areaLabel;                        // Метка с площадью квартиры
    @FXML
    private Label floorLabel;                       // Метка с этажом квартиры
    @FXML
    private Label amenitiesLabel;                   // Список удобств квартиры
    @FXML
    private Label priceLabel;                       // Метка с ценой за день
    @FXML
    private Label descriptionLabel;                 // Метка с описанием квартиры
    @FXML
    private Label ownerNameLabel;                   // Метка с именем владельца
    @FXML
    private Label ownerPhoneLabel;                  // Метка с телефоном владельца
    @FXML
    private Label ownerEmailLabel;                  // Метка с email владельца
    @FXML
    private DatePicker startDatePicker;             // Выбор даты начала аренды
    @FXML
    private DatePicker endDatePicker;               // Выбор даты окончания аренды
    @FXML
    private Label totalPriceLabel;                  // Метка с общей стоимостью аренды
    @FXML
    private Label availabilityLabel;                // Метка с информацией о доступности
    @FXML
    private Button rentButton;                      // Кнопка аренды квартиры
    @FXML
    private Button backButton;                      // Кнопка возврата на главную страницу

    // Поля класса
    private Apartment apartment;                    // Квартира для отображения
    private ApartmentManager apartmentManager;      // Менеджер квартир
    private NumberFormat numberFormat;              // Форматтер для форматирования чисел

    // Устанавливает квартиру для отображения
    public void setApartment(Apartment apartment, ApartmentManager apartmentManager) {
        this.apartment = apartment;

        // Использует Singleton для сохранения данных
        this.apartmentManager = apartmentManager != null ? apartmentManager : ApartmentManager.getInstance();

        this.numberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));
        loadApartmentData();
        setupDatePickers();
    }

    // Открывает форму аренды или сразу форму оплаты, если пользователь уже существует
    @FXML
    private void openRentalForm() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        // Проверяет, что даты выбраны
        if (startDate == null || endDate == null) {
            showError("Необходимо выбрать даты заезда и выезда");
            return;
        }

        // Если пользователь уже существует, переходит сразу к оплате
        User currentUser = apartmentManager.getCurrentUser();
        if (currentUser != null) {
            openPaymentFormDirectly(currentUser, startDate, endDate);
            return;
        }

        // Если пользователя нет, открывает форму ввода данных
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/apartmentmanager/reservation-form-view.fxml"));
            Parent root = loader.load();
            ReservationFormController controller = loader.getController();
            controller.setApartment(apartment, apartmentManager, startDate, endDate);
            Stage stage = (Stage) rentButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setResizable(false);
        } catch (IOException e) {
            showError("Ошибка при открытии формы аренды: " + e.getMessage());
        }
    }

    // Возвращается на главную страницу
    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/apartmentmanager/main-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setResizable(false);
        } catch (IOException e) {
            showError("Ошибка при возврате на главную страницу: " + e.getMessage());
        }
    }

    // Загружает данные квартиры в интерфейс
    private void loadApartmentData() {
        if (apartment == null) {
            return;
        }

        addressLabel.setText(apartment.getAddress());
        roomsLabel.setText(String.valueOf(apartment.getRooms()));
        areaLabel.setText(apartment.getArea() + " м²");
        floorLabel.setText(String.valueOf(apartment.getFloor()));

        List<Amenity> amenities = apartment.getAmenities();
        if (amenities == null || amenities.isEmpty()) {
            amenitiesLabel.setText("Не указаны");
        } else {
            amenitiesLabel.setText(amenities.stream().map(Amenity::getName).collect(Collectors.joining(", ")));
        }

        priceLabel.setText(numberFormat.format(apartment.getPricePerDay()) + " руб./день");

        // Заполняет описание и данные владельца
        descriptionLabel.setText(apartment.getDescription().isEmpty() ? "Описание отсутствует" : apartment.getDescription());
        ownerNameLabel.setText(apartment.getOwnerName().isEmpty() ? "Не указано" : apartment.getOwnerName());
        ownerPhoneLabel.setText(apartment.getOwnerPhone().isEmpty() ? "Не указано" : apartment.getOwnerPhone());
        ownerEmailLabel.setText(apartment.getOwnerEmail().isEmpty() ? "Не указано" : apartment.getOwnerEmail());

        // Устанавливает wrapText для всех меток
        descriptionLabel.setWrapText(true);
        amenitiesLabel.setWrapText(true);
        ownerNameLabel.setWrapText(true);
        ownerPhoneLabel.setWrapText(true);
        ownerEmailLabel.setWrapText(true);

        // Загружает изображение планировки
        loadPlanImage();

        // Настраивает DatePicker с актуальными данными о занятых датах
        setupStartDatePicker();
    }

    // Настраивает startDatePicker с актуальными данными о занятых датах
    private void setupStartDatePicker() {
        // Получает актуальный список занятых периодов
        List<Rental> rentals = apartmentManager.getApartmentRentals(apartment);
        LocalDate today = LocalDate.now();

        // Устанавливает DayCellFactory для отображения всех дат, но блокировки прошедших и занятых
        startDatePicker.setDayCellFactory(_ -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty) {
                    return;
                }

                // Блокирует прошедшие даты (но они остаются видимыми)
                if (date.isBefore(today)) {
                    setDisable(true);
                    setStyle("-fx-opacity: 0.5;"); // Полупрозрачные для прошедших дат
                    return;
                }

                // Проверяет, не попадает ли дата в занятый период
                for (Rental rental : rentals) {
                    if (!date.isBefore(rental.getStartDate()) && !date.isAfter(rental.getEndDate())) {
                        setDisable(true);
                        setStyle("-fx-background-color: #ffcccc;"); // Красный фон для занятых дат
                        return;
                    }
                }

                // Сбрасывает стиль для доступных дат
                setDisable(false);
                setStyle("");
            }
        });
    }

    // Настраивает обработчики для DatePicker
    private void setupDatePickers() {
        // При изменении даты начала обновляет расчет стоимости и пересоздает endDatePicker
        startDatePicker.valueProperty().addListener((_, _, newVal) -> {
            if (newVal != null) {
                // Получает актуальный список занятых периодов
                List<Rental> rentals = apartmentManager.getApartmentRentals(apartment);
                updateEndDatePicker(newVal, rentals);
            }
            if (newVal != null && endDatePicker.getValue() != null) {
                updatePriceAndAvailability();
            }
        });

        // При изменении даты окончания обновляет расчет стоимости
        endDatePicker.valueProperty().addListener((_, _, newVal) -> {
            if (newVal != null && startDatePicker.getValue() != null) {
                updatePriceAndAvailability();
            }
        });
    }

    // Обновляет DatePicker для даты окончания с учетом занятых периодов
    private void updateEndDatePicker(LocalDate startDate, List<Rental> rentals) {
        LocalDate today = LocalDate.now();

        endDatePicker.setDayCellFactory(_ -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty) {
                    return;
                }

                // Блокирует даты до или равные дате начала
                if (!date.isAfter(startDate)) {
                    setDisable(true);
                    setStyle("-fx-opacity: 0.5;");
                    return;
                }

                // Блокирует прошедшие даты (но они остаются видимыми)
                if (date.isBefore(today)) {
                    setDisable(true);
                    setStyle("-fx-opacity: 0.5;"); // Полупрозрачные для прошедших дат
                    return;
                }

                // Проверяет, не пересекается ли период [startDate, date] с занятыми периодами
                for (Rental rental : rentals) {
                    if (rental.overlaps(startDate, date)) {
                        setDisable(true);
                        setStyle("-fx-background-color: #ffcccc;"); // Красный фон для занятых дат
                        return;
                    }
                }

                // Сбрасывает стиль для доступных дат
                setDisable(false);
                setStyle("");
            }
        });
    }

    // Обновляет расчет стоимости и проверку доступности
    private void updatePriceAndAvailability() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate == null || endDate == null) {
            totalPriceLabel.setText("");
            availabilityLabel.setText("");
            rentButton.setDisable(true);
            return;
        }

        // Проверяет, что дата окончания позже даты начала
        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            availabilityLabel.setText("Дата выезда должна быть позже даты заезда");
            availabilityLabel.setStyle("-fx-text-fill: red;");
            totalPriceLabel.setText("");
            rentButton.setDisable(true);
            return;
        }

        // Если даты выбраны, значит они доступны (занятые даты заблокированы в DatePicker)
        // Вычисляет стоимость (работа с числами)
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        int totalPrice = apartment.getPricePerDay() * (int)days;

        totalPriceLabel.setText("Общая стоимость: " + numberFormat.format(totalPrice) + " руб. (" + days + " дней)");
        availabilityLabel.setText("");
        rentButton.setDisable(false);
    }

    // Загружает изображение планировки
    private void loadPlanImage() {
        try {
            String imagePath = apartment.getPlan();
            if (imagePath != null && !imagePath.isEmpty()) {
                InputStream imageStream = getClass().getResourceAsStream("/com/apartmentmanager/images/" + imagePath);
                if (imageStream != null) {
                    Image image = new Image(imageStream);
                    planImageView.setImage(image);
                } else {
                    // Создает заглушку, если изображение не найдено
                    createPlaceholderForImageView(planImageView);
                }
            } else {
                createPlaceholderForImageView(planImageView);
            }
        } catch (Exception e) {
            createPlaceholderForImageView(planImageView);
        }
    }

    // Создает заглушку для ImageView
    private void createPlaceholderForImageView(ImageView imageView) {
        imageView.setStyle("-fx-background-color: #f0f0f0;");
    }

    // Открывает форму оплаты напрямую, минуя форму ввода данных
    private void openPaymentFormDirectly(User user, LocalDate startDate, LocalDate endDate) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/apartmentmanager/payment-view.fxml"));
            Parent root = loader.load();
            PaymentController controller = loader.getController();
            controller.setApartmentData(apartment, user, startDate, endDate, apartmentManager);
            Stage stage = (Stage) rentButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setResizable(false);
        } catch (IOException e) {
            showError("Ошибка при открытии формы оплаты: " + e.getMessage());
        }
    }

    // Обновляет данные квартиры после аренды
    public void refreshApartmentData() {
        // Сбрасывает выбранные даты
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        totalPriceLabel.setText("");
        availabilityLabel.setText("");
        rentButton.setDisable(true);

        // Пересоздает DatePicker с актуальными данными о занятых датах
        setupStartDatePicker();

        // Сбрасывает endDatePicker
        endDatePicker.setDayCellFactory(null);
    }

    // Показывает сообщение об ошибке
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
