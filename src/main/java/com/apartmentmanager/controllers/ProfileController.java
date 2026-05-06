package com.apartmentmanager.controllers;

import com.apartmentmanager.models.Apartment;
import com.apartmentmanager.models.ApartmentManager;
import com.apartmentmanager.models.Rental;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

// Контроллер личного кабинета
public class ProfileController {
    // Поля FXML компонентов
    @FXML
    private Button backButton;                      // Кнопка возврата на главную страницу
    @FXML
    private Label userInfoLabel;                    // Метка с информацией о пользователе
    @FXML
    private Label noReservationsLabel;              // Метка для отображения сообщения об отсутствии аренд
    @FXML
    private Label myRentalsLabel;                   // Заголовок блока аренд
    @FXML
    private VBox reservationsContainer;             // Контейнер для отображения списка аренд
    @FXML
    private VBox authBox;                           // Блок формы входа (виден только неавторизованным)
    @FXML
    private TextField emailField;                   // Поле email для входа
    @FXML
    private PasswordField passwordField;            // Поле пароля для входа
    @FXML
    private Label authMessageLabel;                 // Сообщения об ошибке/успехе входа
    @FXML
    private Button logoutButton;                    // Кнопка выхода, показывается только после авторизации

    // Поля класса
    private ApartmentManager apartmentManager;      // Менеджер квартир
    private NumberFormat numberFormat;              // Форматтер для форматирования чисел

    // Устанавливает менеджер квартир
    public void setApartmentManager(ApartmentManager apartmentManager) {
        // Использует Singleton для сохранения данных
        this.apartmentManager = apartmentManager != null ? apartmentManager : ApartmentManager.getInstance();

        this.numberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));
        loadRentals();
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

    // Загружает и отображает аренды пользователя
    private void loadRentals() {
        reservationsContainer.getChildren().clear();

        // Получает текущего пользователя
        var currentUser = apartmentManager.getCurrentUser();

        // Проверяет, установлен ли пользователь
        if (currentUser == null) {
            userInfoLabel.setText("Личный кабинет");
            authBox.setVisible(true);
            authBox.setManaged(true);
            logoutButton.setVisible(false);
            logoutButton.setManaged(false);
            myRentalsLabel.setVisible(false);
            myRentalsLabel.setManaged(false);
            authMessageLabel.setText("");
            noReservationsLabel.setText("");
            noReservationsLabel.setVisible(false);
            noReservationsLabel.setManaged(false);
            return;
        }

        userInfoLabel.setText("Личный кабинет: " + currentUser.getName());
        authBox.setVisible(false);
        authBox.setManaged(false);
        logoutButton.setVisible(true);
        logoutButton.setManaged(true);
        myRentalsLabel.setVisible(true);
        myRentalsLabel.setManaged(true);
        authMessageLabel.setText("Вы вошли как " + currentUser.getEmail());

        // Получает список аренд пользователя
        List<Rental> rentals = apartmentManager.getUserRentals();

        // Проверяет, есть ли аренды
        if (rentals.isEmpty()) {
            noReservationsLabel.setText("");
            noReservationsLabel.setVisible(false);
            noReservationsLabel.setManaged(false);
            return;
        }

        noReservationsLabel.setVisible(false);
        noReservationsLabel.setManaged(false);

        // Отображает каждую аренду циклом for
        for (Rental rental : rentals) {
            reservationsContainer.getChildren().add(createRentalCard(rental));
        }
    }

    @FXML
    private void login() {
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText().trim();
        if (email.isEmpty() || password.isEmpty()) {
            authMessageLabel.setText("Введите email и пароль.");
            return;
        }
        var user = apartmentManager.login(email, password);
        if (user == null) {
            authMessageLabel.setText("Неверный email или пароль.");
            return;
        }
        emailField.clear();
        passwordField.clear();
        loadRentals();
    }

    // Выход из аккаунта и возврат экрана в состояние "не авторизован"
    @FXML
    private void logout() {
        apartmentManager.logout();
        emailField.clear();
        passwordField.clear();
        loadRentals();
    }

    // Создает карточку аренды для отображения
    private VBox createRentalCard(Rental rental) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 15; -fx-background-radius: 5;");
        card.setPrefWidth(1100);
        Apartment apartment = rental.getApartment();
        HBox mainInfo = new HBox(20);

        // Создает изображение планировки
        ImageView imageView = createImageView(apartment.getPlan());
        VBox infoBox = new VBox(8);
        infoBox.setPrefWidth(900);
        Label addressLabel = new Label(apartment.getAddress());
        addressLabel.setStyle("-fx-font-size: 16px;");
        addressLabel.setWrapText(true);
        addressLabel.setMaxWidth(900);

        HBox details = new HBox(15);
        Label roomsLabel = new Label(apartment.getRooms() + " комн.");
        roomsLabel.setWrapText(true);
        Label areaLabel = new Label(apartment.getArea() + " м²");
        areaLabel.setWrapText(true);
        Label floorLabel = new Label(apartment.getFloor() + " этаж");
        floorLabel.setWrapText(true);
        details.getChildren().addAll(roomsLabel, areaLabel, floorLabel);

        HBox priceInfo = new HBox(15);
        Label priceLabel = new Label(numberFormat.format(apartment.getPricePerDay()) + " руб./день");
        priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #0066cc;");
        priceLabel.setWrapText(true);
        priceInfo.getChildren().addAll(priceLabel);

        Label periodLabel = new Label("Период: " + rental.getFormattedPeriod());
        periodLabel.setStyle("-fx-font-size: 14px;");
        periodLabel.setWrapText(true);
        periodLabel.setMaxWidth(900);

        Label totalPriceLabel = new Label("Общая стоимость: " + numberFormat.format(rental.getTotalPrice()) + " руб. (" + rental.getDaysCount() + " дней)");
        totalPriceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #0066cc;");
        totalPriceLabel.setWrapText(true);
        totalPriceLabel.setMaxWidth(900);

        Label paymentStatusLabel = new Label(rental.isPaid() ? "Оплачено ✓" : "Не оплачено");
        paymentStatusLabel.setStyle(rental.isPaid() ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        paymentStatusLabel.setWrapText(true);

        Button cancelRentalButton = new Button("Отменить аренду");
        cancelRentalButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        cancelRentalButton.setOnAction(_ -> cancelRental(rental));

        Button detailButton = new Button("Подробнее");
        detailButton.setOnAction(_ -> openApartmentDetail(apartment));

        HBox buttonsBox = new HBox(10);
        buttonsBox.getChildren().addAll(detailButton, cancelRentalButton);

        infoBox.getChildren().addAll(addressLabel, details, priceInfo, periodLabel, totalPriceLabel, paymentStatusLabel, buttonsBox);

        mainInfo.getChildren().addAll(imageView, infoBox);
        card.getChildren().add(mainInfo);

        return card;
    }

    // Создает ImageView для отображения изображения
    private ImageView createImageView(String imagePath) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(150);
        imageView.setFitHeight(150);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        try {
            // Загружает изображение из ресурсов
            InputStream imageStream = getClass().getResourceAsStream("/com/apartmentmanager/images/" + imagePath);
            if (imageStream != null) {
                Image image = new Image(imageStream);
                imageView.setImage(image);
            } else {
                // Создает заглушку, если изображение не найдено
                imageView.setStyle("-fx-background-color: #f0f0f0;");
            }
        } catch (Exception e) {
            // Создает заглушку в случае ошибки
            imageView.setStyle("-fx-background-color: #f0f0f0;");
        }

        return imageView;
    }

    // Отменяет аренду квартиры
    private void cancelRental(Rental rental) {
        try {
            // Обрабатывает исключения при отмене аренды
            boolean success = apartmentManager.cancelRental(rental);

            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Аренда отменена");
                alert.setHeaderText(null);
                alert.setContentText("Аренда успешно отменена!\n\nДеньги будут возвращены на карту, с которой была произведена оплата, в течение 3-5 рабочих дней.");
                alert.showAndWait();

                // Обновляет список аренд
                loadRentals();
            } else {
                showError("Не удалось отменить аренду");
            }

        } catch (Exception e) {
            showError("Ошибка при отмене аренды: " + e.getMessage());
        }
    }

    // Открывает детальную страницу квартиры
    private void openApartmentDetail(Apartment apartment) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/apartmentmanager/apartment-detail-view.fxml"));
            Parent root = loader.load();

            ApartmentDetailController controller = loader.getController();
            controller.setApartment(apartment, apartmentManager);

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setResizable(false);
        } catch (IOException e) {
            showError("Ошибка при открытии страницы квартиры: " + e.getMessage());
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
