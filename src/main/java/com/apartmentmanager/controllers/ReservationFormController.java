package com.apartmentmanager.controllers;

import com.apartmentmanager.models.Apartment;
import com.apartmentmanager.models.ApartmentManager;
import com.apartmentmanager.models.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Random;

// Контроллер формы аренды
public class ReservationFormController {
    // Поля FXML компонентов
    @FXML
    private Label apartmentInfoLabel;                       // Метка с информацией о квартире
    @FXML
    private Label periodLabel;                              // Метка с периодом аренды
    @FXML
    private Label priceLabel;                               // Метка со стоимостью аренды
    @FXML
    private TextField nameField;                            // Поле ввода имени пользователя
    @FXML
    private TextField emailField;                           // Поле ввода email пользователя
    @FXML
    private TextField phoneField;                           // Поле ввода телефона пользователя
    @FXML
    private Label errorLabel;                               // Метка для отображения ошибок
    @FXML
    private Button submitButton;                            // Кнопка отправки формы
    @FXML
    private Button cancelButton;                            // Кнопка отмены

    // Поля класса
    private Apartment apartment;                            // Квартира для аренды
    private ApartmentManager apartmentManager;              // Менеджер квартир
    private LocalDate startDate;                            // Дата начала аренды
    private LocalDate endDate;                              // Дата окончания аренды

    // Устанавливает данные для формы аренды
    public void setApartment(Apartment apartment, ApartmentManager apartmentManager, LocalDate startDate, LocalDate endDate) {
        this.apartment = apartment;
        this.apartmentManager = apartmentManager;
        this.startDate = startDate;
        this.endDate = endDate;

        if (apartment != null) {
            apartmentInfoLabel.setText("Квартира: " + apartment.getAddress());
        }

        if (startDate != null && endDate != null) {
            periodLabel.setText("Период: " + startDate + " - " + endDate);
            // Вычисляет стоимость (работа с числами)
            long days = ChronoUnit.DAYS.between(startDate, endDate);
            int totalPrice = apartment.getPricePerDay() * (int)days;
            NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));
            priceLabel.setText("Стоимость: " + numberFormat.format(totalPrice) + " руб. (" + days + " дней)");
        }
    }

    // Обрабатывает отправку формы аренды
    @FXML
    private void submitReservation() {
        errorLabel.setText("");
        try {
            // Получает данные из полей ввода
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();

            if (email == null || email.trim().isEmpty()) {
                errorLabel.setText("Поле 'Email' обязательно для заполнения");
                return;
            }

            // Создает пользователя только если его еще нет
            User user = apartmentManager.getCurrentUser();
            if (user == null) {
                if (apartmentManager.isUserEmailRegistered(email)) {
                    errorLabel.setText("Пользователь с таким email уже существует. Войдите в личный кабинет для бронирования.");
                    return;
                }
                user = new User(name, phone, email, generateTemporaryPassword());
                apartmentManager.setCurrentUser(user);
            } else if (!user.getEmail().equalsIgnoreCase(email.trim())) {
                errorLabel.setText("Вы авторизованы под другим email. Используйте данные текущего аккаунта.");
                return;
            }

            // Проверяет доступность квартиры на выбранный период
            if (!apartmentManager.isApartmentAvailable(apartment, startDate, endDate)) {
                errorLabel.setText("Квартира занята на выбранный период");
                return;
            }

            // Переходит к форме оплаты (аренда будет создана только после успешной оплаты)
            openPaymentForm(user);

        } catch (Exception e) {
            errorLabel.setText("Произошла ошибка: " + e.getMessage());
        }
    }

    // Генерирует временный пароль для нового пользователя (показывается после успешной оплаты)
    private String generateTemporaryPassword() {
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    // Отменяет аренду и возвращается на детальную страницу
    @FXML
    private void cancel() {
        goBackToDetail();
    }

    // Открывает форму оплаты
    private void openPaymentForm(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/apartmentmanager/payment-view.fxml"));
            Parent root = loader.load();
            PaymentController controller = loader.getController();
            controller.setApartmentData(apartment, user, startDate, endDate, apartmentManager);
            Stage stage = (Stage) submitButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
        } catch (IOException e) {
            showError("Ошибка при открытии формы оплаты: " + e.getMessage());
        }
    }

    // Возвращается на детальную страницу квартиры
    private void goBackToDetail() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/apartmentmanager/apartment-detail-view.fxml"));
            Parent root = loader.load();
            ApartmentDetailController controller = loader.getController();
            controller.setApartment(apartment, apartmentManager);
            controller.refreshApartmentData(); // Обновляет данные
            Stage stage = (Stage) cancelButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setResizable(false);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText(null);
            alert.setContentText("Ошибка при возврате: " + e.getMessage());
            alert.showAndWait();
        }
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
