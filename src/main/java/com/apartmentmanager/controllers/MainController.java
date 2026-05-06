package com.apartmentmanager.controllers;

import com.apartmentmanager.models.Apartment;
import com.apartmentmanager.models.ApartmentFilter;
import com.apartmentmanager.models.ApartmentManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

// Контроллер главной страницы приложения
public class MainController {
    // Поля FXML компонентов для фильтров
    @FXML
    private TextField minPriceField;                 // Поле ввода минимальной цены
    @FXML
    private TextField maxPriceField;                // Поле ввода максимальной цены
    @FXML
    private TextField minAreaField;                 // Поле ввода минимальной площади
    @FXML
    private TextField maxAreaField;                 // Поле ввода максимальной площади
    @FXML
    private TextField minRoomsField;                // Поле ввода минимального количества комнат
    @FXML
    private TextField maxRoomsField;                // Поле ввода максимального количества комнат
    @FXML
    private TextField minFloorField;                // Поле ввода минимального этажа
    @FXML
    private TextField maxFloorField;                // Поле ввода максимального этажа
    @FXML
    private DatePicker filterStartDatePicker;       // Выбор даты начала периода для фильтрации
    @FXML
    private DatePicker filterEndDatePicker;         // Выбор даты окончания периода для фильтрации
    @FXML
    private Button profileButton;                   // Кнопка открытия личного кабинета
    @FXML
    private VBox apartmentsContainer;               // Контейнер для отображения списка квартир
    @FXML
    private Label resultCountLabel;                 // Метка с количеством найденных квартир

    // Поля класса
    private ApartmentManager apartmentManager;      // Менеджер квартир
    private NumberFormat numberFormat;              // Форматтер для форматирования чисел

    // Инициализирует контроллер
    @FXML
    public void initialize() {
        // Использует Singleton для сохранения данных
        apartmentManager = ApartmentManager.getInstance();

        numberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));
        loadFilterToFields();
        loadApartments();
    }
    
    // Загружает значения текущего фильтра в поля ввода
    private void loadFilterToFields() {
        ApartmentFilter currentFilter = apartmentManager.getCurrentFilter();
        if (currentFilter == null) {
            return;
        }
        
        // Загружает значения цены
        if (currentFilter.getMinPrice() != null) {
            minPriceField.setText(String.valueOf(currentFilter.getMinPrice()));
        }
        if (currentFilter.getMaxPrice() != null) {
            maxPriceField.setText(String.valueOf(currentFilter.getMaxPrice()));
        }
        
        // Загружает значения площади
        if (currentFilter.getMinArea() != null) {
            minAreaField.setText(String.valueOf(currentFilter.getMinArea()));
        }
        if (currentFilter.getMaxArea() != null) {
            maxAreaField.setText(String.valueOf(currentFilter.getMaxArea()));
        }
        
        // Загружает значения количества комнат
        if (currentFilter.getMinRooms() != null) {
            minRoomsField.setText(String.valueOf(currentFilter.getMinRooms()));
        }
        if (currentFilter.getMaxRooms() != null) {
            maxRoomsField.setText(String.valueOf(currentFilter.getMaxRooms()));
        }
        
        // Загружает значения этажа
        if (currentFilter.getMinFloor() != null) {
            minFloorField.setText(String.valueOf(currentFilter.getMinFloor()));
        }
        if (currentFilter.getMaxFloor() != null) {
            maxFloorField.setText(String.valueOf(currentFilter.getMaxFloor()));
        }
        
        // Загружает значения дат
        if (currentFilter.getFilterStartDate() != null) {
            filterStartDatePicker.setValue(currentFilter.getFilterStartDate());
        }
        if (currentFilter.getFilterEndDate() != null) {
            filterEndDatePicker.setValue(currentFilter.getFilterEndDate());
        }
    }

    // Применяет фильтры к списку квартир
    @FXML
    private void applyFilters() {
        try {
            ApartmentFilter filter = new ApartmentFilter();

            // Парсит значения из полей ввода (работа со строками и числами)
            String minPriceText = minPriceField.getText().trim();
            if (!minPriceText.isEmpty()) {
                try {
                    int minPrice = Integer.parseInt(minPriceText);
                    filter.setMinPrice(minPrice);
                } catch (NumberFormatException e) {
                    showError("Неверный формат минимальной цены");
                    return;
                }
            }

            String maxPriceText = maxPriceField.getText().trim();
            if (!maxPriceText.isEmpty()) {
                try {
                    int maxPrice = Integer.parseInt(maxPriceText);
                    filter.setMaxPrice(maxPrice);
                } catch (NumberFormatException e) {
                    showError("Неверный формат максимальной цены");
                    return;
                }
            }

            String minAreaText = minAreaField.getText().trim();
            if (!minAreaText.isEmpty()) {
                try {
                    double minArea = Double.parseDouble(minAreaText);
                    filter.setMinArea(minArea);
                } catch (NumberFormatException e) {
                    showError("Неверный формат минимальной площади");
                    return;
                }
            }

            String maxAreaText = maxAreaField.getText().trim();
            if (!maxAreaText.isEmpty()) {
                try {
                    double maxArea = Double.parseDouble(maxAreaText);
                    filter.setMaxArea(maxArea);
                } catch (NumberFormatException e) {
                    showError("Неверный формат максимальной площади");
                    return;
                }
            }

            String minRoomsText = minRoomsField.getText().trim();
            if (!minRoomsText.isEmpty()) {
                try {
                    int minRooms = Integer.parseInt(minRoomsText);
                    filter.setMinRooms(minRooms);
                } catch (NumberFormatException e) {
                    showError("Неверный формат минимального количества комнат");
                    return;
                }
            }

            String maxRoomsText = maxRoomsField.getText().trim();
            if (!maxRoomsText.isEmpty()) {
                try {
                    int maxRooms = Integer.parseInt(maxRoomsText);
                    filter.setMaxRooms(maxRooms);
                } catch (NumberFormatException e) {
                    showError("Неверный формат максимального количества комнат");
                    return;
                }
            }

            String minFloorText = minFloorField.getText().trim();
            if (!minFloorText.isEmpty()) {
                try {
                    int minFloor = Integer.parseInt(minFloorText);
                    filter.setMinFloor(minFloor);
                } catch (NumberFormatException e) {
                    showError("Неверный формат минимального этажа");
                    return;
                }
            }

            String maxFloorText = maxFloorField.getText().trim();
            if (!maxFloorText.isEmpty()) {
                try {
                    int maxFloor = Integer.parseInt(maxFloorText);
                    filter.setMaxFloor(maxFloor);
                } catch (NumberFormatException e) {
                    showError("Неверный формат максимального этажа");
                    return;
                }
            }

            LocalDate startDate = filterStartDatePicker.getValue();
            LocalDate endDate = filterEndDatePicker.getValue();
            if (startDate != null && endDate != null) {
                filter.setFilterStartDate(startDate);
                filter.setFilterEndDate(endDate);
            } else if (startDate != null || endDate != null) {
                showError("Необходимо указать обе даты для фильтрации по периоду");
                return;
            }

            apartmentManager.setCurrentFilter(filter);
            loadApartments();

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Ошибка при применении фильтров: " + e.getMessage());
        }
    }

    // Сбрасывает все фильтры
    @FXML
    private void resetFilters() {
        minPriceField.clear();
        maxPriceField.clear();
        minAreaField.clear();
        maxAreaField.clear();
        minRoomsField.clear();
        maxRoomsField.clear();
        minFloorField.clear();
        maxFloorField.clear();
        filterStartDatePicker.setValue(null);
        filterEndDatePicker.setValue(null);
        apartmentManager.setCurrentFilter(new ApartmentFilter());
        loadApartments();
    }

    // Открывает личный кабинет
    @FXML
    private void openProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/apartmentmanager/profile-view.fxml"));
            Parent root = loader.load();
            ProfileController controller = loader.getController();
            controller.setApartmentManager(apartmentManager);
            Stage stage = (Stage) profileButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setResizable(false);
        } catch (IOException e) {
            showError("Ошибка при открытии личного кабинета: " + e.getMessage());
        }
    }

    // Загружает и отображает квартиры
    private void loadApartments() {
        apartmentsContainer.getChildren().clear();
        List<Apartment> apartments = apartmentManager.getFilteredApartments();

        // Отображает каждую квартиру циклом for
        for (Apartment apartment : apartments) {
            apartmentsContainer.getChildren().add(createApartmentCard(apartment));
        }

        // Обновляет счетчик результатов
        updateResultCount(apartments.size());
    }

    // Создает карточку квартиры для отображения в каталоге
    private VBox createApartmentCard(Apartment apartment) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 15; -fx-background-radius: 5;");
        card.setPrefWidth(900);
        HBox mainInfo = new HBox(20);

        // Создает изображение планировки
        ImageView imageView = createImageView(apartment.getPlan());
        VBox infoBox = new VBox(8);
        infoBox.setPrefWidth(700);

        Label addressLabel = new Label(apartment.getAddress());
        addressLabel.setStyle("-fx-font-size: 16px;");
        addressLabel.setWrapText(true);
        addressLabel.setMaxWidth(700);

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

        Button detailButton = new Button("Подробнее");
        detailButton.setOnAction(_ -> openApartmentDetail(apartment));

        infoBox.getChildren().addAll(addressLabel, details, priceInfo, detailButton);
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
                createPlaceholder(imageView);
            }
        } catch (Exception e) {
            // Создает заглушку в случае ошибки
            createPlaceholder(imageView);
        }

        return imageView;
    }

    // Создает заглушку для изображения
    private void createPlaceholder(ImageView imageView) {
        // Создает простое изображение-заглушку
        imageView.setStyle("-fx-background-color: #f0f0f0;");
    }

    // Открывает детальную страницу квартиры
    private void openApartmentDetail(Apartment apartment) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/apartmentmanager/apartment-detail-view.fxml"));
            Parent root = loader.load();
            ApartmentDetailController controller = loader.getController();
            controller.setApartment(apartment, apartmentManager);
            Stage stage = (Stage) apartmentsContainer.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setResizable(false);
        } catch (IOException e) {
            showError("Ошибка при открытии страницы квартиры: " + e.getMessage());
        }
    }

    // Обновляет счетчик результатов
    private void updateResultCount(int count) {
        resultCountLabel.setText("Найдено: " + count);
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
