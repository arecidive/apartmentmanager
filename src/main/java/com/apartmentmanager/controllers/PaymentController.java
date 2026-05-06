package com.apartmentmanager.controllers;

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
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Random;

// Контроллер формы оплаты
public class PaymentController {
    // Поля FXML компонентов
    @FXML
    private Label apartmentInfoLabel;                       // Метка с информацией о квартире
    @FXML
    private Label periodLabel;                              // Метка с периодом аренды
    @FXML
    private Label totalPriceLabel;                          // Метка с общей суммой к оплате
    @FXML
    private TextField cardNumberField;                      // Поле ввода номера карты
    @FXML
    private TextField expiryMonthField;                     // Поле ввода месяца окончания срока действия карты
    @FXML
    private TextField expiryYearField;                      // Поле ввода года окончания срока действия карты
    @FXML
    private TextField cvvField;                             // Поле ввода CVV кода карты
    @FXML
    private TextField cardHolderField;                      // Поле ввода имени держателя карты
    @FXML
    private Label errorLabel;                               // Метка для отображения ошибок
    @FXML
    private Button payButton;                               // Кнопка оплаты
    @FXML
    private Button cancelButton;                            // Кнопка отмены

    // Поля класса
    private Apartment apartment;                            // Квартира для аренды
    private User user;                                      // Пользователь, который арендует
    private LocalDate startDate;                            // Дата начала аренды
    private LocalDate endDate;                              // Дата окончания аренды
    private ApartmentManager apartmentManager;              // Менеджер квартир

    // Устанавливает данные для формы оплаты
    public void setApartmentData(Apartment apartment, User user, LocalDate startDate, LocalDate endDate, ApartmentManager apartmentManager) {
        this.apartment = apartment;
        this.user = user;
        this.startDate = startDate;
        this.endDate = endDate;

        // Использует Singleton для сохранения данных
        this.apartmentManager = apartmentManager != null ? apartmentManager : ApartmentManager.getInstance();

        if (apartment != null && startDate != null && endDate != null) {
            apartmentInfoLabel.setText("Квартира: " + apartment.getAddress());
            periodLabel.setText("Период: " + startDate + " - " + endDate);

            // Вычисляет стоимость
            long days = ChronoUnit.DAYS.between(startDate, endDate);
            int totalPrice = apartment.getPricePerDay() * (int) days;
            NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));
            totalPriceLabel.setText("Сумма к оплате: " + numberFormat.format(totalPrice) + " руб. (" + days + " дней)");
        }
    }

    // Обрабатывает оплату
    @FXML
    private void processPayment() {
        errorLabel.setText("");
        try {
            // Получает данные из полей ввода (работа со строками)
            String cardNumber = cardNumberField.getText().trim().replaceAll("\\s+", "");
            String expiryMonth = expiryMonthField.getText().trim();
            String expiryYear = expiryYearField.getText().trim();
            String cvv = cvvField.getText().trim();
            String cardHolder = cardHolderField.getText().trim();

            // Проверяет поля
            if (cardNumber.isEmpty()) {
                errorLabel.setText("Поле 'Номер карты' обязательно для заполнения");
                return;
            }

            if (expiryMonth.isEmpty() || expiryYear.isEmpty()) {
                errorLabel.setText("Поля 'Срок действия' обязательны для заполнения");
                return;
            }

            if (cvv.isEmpty()) {
                errorLabel.setText("Поле 'CVV' обязательно для заполнения");
                return;
            }

            if (cardHolder.isEmpty()) {
                errorLabel.setText("Поле 'Имя держателя карты' обязательно для заполнения");
                return;
            }

            if (cardNumber.length() < 13 || cardNumber.length() > 19) {
                errorLabel.setText("Номер карты должен содержать от 13 до 19 цифр");
                return;
            }

            if (!cardNumber.matches("\\d+")) {
                errorLabel.setText("Номер карты должен содержать только цифры");
                return;
            }

            try {
                int month = Integer.parseInt(expiryMonth);
                if (month < 1 || month > 12) {
                    errorLabel.setText("Месяц должен быть от 1 до 12");
                    return;
                }
            } catch (NumberFormatException e) {
                errorLabel.setText("Неверный формат месяца");
                return;
            }

            try {
                int year = Integer.parseInt(expiryYear);
                int currentYear = java.time.Year.now().getValue();
                if (year < currentYear || year > currentYear + 10) {
                    errorLabel.setText("Неверный год");
                    return;
                }
            } catch (NumberFormatException e) {
                errorLabel.setText("Неверный формат года");
                return;
            }

            if (cvv.length() != 3) {
                errorLabel.setText("CVV должен содержать 3");
                return;
            }

            if (!cvv.matches("\\d+")) {
                errorLabel.setText("CVV должен содержать только цифры");
                return;
            }

            // Фейковая обработка оплаты
            payButton.setDisable(true);
            payButton.setText("Обработка...");

            // Имитирует задержку обработки платежа
            new Thread(() -> {
                try {
                    Thread.sleep(1500); // Имитирует задержку

                    // Фейковая проверка карты
                    Random random = new Random();
                    boolean paymentSuccess = random.nextDouble() < 0.9;

                    javafx.application.Platform.runLater(() -> {
                        if (paymentSuccess) {
                            // Создает аренду только после успешной оплаты
                            try {
                                // Если user еще без id, это первое бронирование нового пользователя
                                boolean firstBooking = user.getId() <= 0;
                                String issuedPassword = user.getPassword();
                                Rental rental = apartmentManager.createRental(apartment, user, startDate, endDate);
                                apartmentManager.confirmPayment(rental);
                                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                                alert.setTitle("Оплата успешна");
                                alert.setHeaderText(null);
                                String successMessage = "Оплата прошла успешно! Аренда подтверждена.";
                                if (firstBooking) {
                                    // На первом бронировании показываем сгенерированный пароль для последующего входа
                                    successMessage += "\n\nВаш пароль для входа в личный кабинет: " + issuedPassword
                                            + "\nСохраните его. По email и паролю можно войти после перезапуска приложения.";
                                }
                                alert.setContentText(successMessage);
                                alert.showAndWait();

                                // Возвращается на детальную страницу
                                goBackToDetail();
                            } catch (Exception e) {
                                payButton.setDisable(false);
                                payButton.setText("Оплатить");
                                errorLabel.setText("Ошибка при создании аренды: " + e.getMessage());
                            }
                        } else {
                            payButton.setDisable(false);
                            payButton.setText("Оплатить");
                            errorLabel.setText("Ошибка оплаты. Пожалуйста, проверьте данные карты и попробуйте снова.");
                        }
                    });
                } catch (InterruptedException e) {
                    javafx.application.Platform.runLater(() -> {
                        payButton.setDisable(false);
                        payButton.setText("Оплатить");
                        errorLabel.setText("Ошибка при обработке платежа");
                    });
                }
            }).start();

        } catch (Exception e) {
            errorLabel.setText("Произошла ошибка: " + e.getMessage());
            payButton.setDisable(false);
            payButton.setText("Оплатить");
        }
    }

    // Отменяет оплату и возвращается на детальную страницу
    @FXML
    private void cancel() {
        goBackToDetail();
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
}
