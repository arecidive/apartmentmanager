package com.apartmentmanager.models;

import java.time.LocalDate;

// Класс для фильтрации квартир по различным критериям
public class ApartmentFilter {
    // Константы для ограничений значений
    private static final int MAX_PRICE = 1_000_000;                // Максимальная цена за день
    private static final double MAX_AREA = 10_000.0;               // Максимальная площадь в м²
    private static final int MAX_ROOMS = 100;                      // Максимальное количество комнат
    private static final int MAX_FLOOR = 200;                      // Максимальный этаж
    private static final int MAX_YEARS_FROM_TODAY = 1;             // Максимальный период от сегодняшнего дня

    // Поля класса
    private Integer minPrice;                                      // Минимальная цена за день
    private Integer maxPrice;                                      // Максимальная цена за день
    private Double minArea;                                        // Минимальная площадь
    private Double maxArea;                                        // Максимальная площадь
    private Integer minRooms;                                      // Минимальное количество комнат
    private Integer maxRooms;                                      // Максимальное количество комнат
    private Integer minFloor;                                      // Минимальный этаж
    private Integer maxFloor;                                      // Максимальный этаж
    private LocalDate filterStartDate;                             // Дата начала для проверки доступности
    private LocalDate filterEndDate;                               // Дата окончания для проверки доступности

    // Создает объект фильтра со значениями по умолчанию
    public ApartmentFilter() {
        this.minPrice = null;
        this.maxPrice = null;
        this.minArea = null;
        this.maxArea = null;
        this.minRooms = null;
        this.maxRooms = null;
        this.minFloor = null;
        this.maxFloor = null;
        this.filterStartDate = null;
        this.filterEndDate = null;
    }

    // Возвращает минимальную цену за день
    public Integer getMinPrice() {
        return minPrice;
    }

    // Возвращает максимальную цену за день
    public Integer getMaxPrice() {
        return maxPrice;
    }

    // Возвращает минимальную площадь
    public Double getMinArea() {
        return minArea;
    }

    // Возвращает максимальную площадь
    public Double getMaxArea() {
        return maxArea;
    }

    // Возвращает минимальное количество комнат
    public Integer getMinRooms() {
        return minRooms;
    }

    // Возвращает максимальное количество комнат
    public Integer getMaxRooms() {
        return maxRooms;
    }

    // Возвращает минимальный этаж
    public Integer getMinFloor() {
        return minFloor;
    }

    // Возвращает максимальный этаж
    public Integer getMaxFloor() {
        return maxFloor;
    }

    // Возвращает дату начала периода для проверки доступности
    public LocalDate getFilterStartDate() {
        return filterStartDate;
    }

    // Возвращает дату окончания периода для проверки доступности
    public LocalDate getFilterEndDate() {
        return filterEndDate;
    }

    // Устанавливает минимальную цену за день
    public void setMinPrice(Integer minPrice) {
        validatePrice(minPrice);
        this.minPrice = minPrice;
    }

    // Устанавливает максимальную цену за день
    public void setMaxPrice(Integer maxPrice) {
        validatePrice(maxPrice);
        if (maxPrice != null && minPrice != null && maxPrice < minPrice) {
            throw new IllegalArgumentException("Максимальная цена не может быть меньше минимальной");
        }
        this.maxPrice = maxPrice;
    }

    // Устанавливает минимальную площадь квартиры
    public void setMinArea(Double minArea) {
        validateArea(minArea);
        this.minArea = minArea;
    }

    // Устанавливает максимальную площадь квартиры
    public void setMaxArea(Double maxArea) {
        validateArea(maxArea);
        if (maxArea != null && minArea != null && maxArea < minArea) {
            throw new IllegalArgumentException("Максимальная площадь не может быть меньше минимальной");
        }
        this.maxArea = maxArea;
    }

    // Устанавливает минимальное количество комнат
    public void setMinRooms(Integer minRooms) {
        validateRooms(minRooms);
        this.minRooms = minRooms;
    }

    // Устанавливает максимальное количество комнат
    public void setMaxRooms(Integer maxRooms) {
        validateRooms(maxRooms);
        if (maxRooms != null && minRooms != null && maxRooms < minRooms) {
            throw new IllegalArgumentException("Максимальное количество комнат не может быть меньше минимального");
        }
        this.maxRooms = maxRooms;
    }

    // Устанавливает минимальный этаж
    public void setMinFloor(Integer minFloor) {
        validateFloor(minFloor);
        this.minFloor = minFloor;
    }

    // Устанавливает максимальный этаж
    public void setMaxFloor(Integer maxFloor) {
        validateFloor(maxFloor);
        if (maxFloor != null && minFloor != null && maxFloor < minFloor) {
            throw new IllegalArgumentException("Максимальный этаж не может быть меньше минимального");
        }
        this.maxFloor = maxFloor;
    }

    // Устанавливает дату начала периода для проверки доступности
    public void setFilterStartDate(LocalDate filterStartDate) {
        validateDate(filterStartDate);
        this.filterStartDate = filterStartDate;
    }

    // Устанавливает дату окончания периода для проверки доступности
    public void setFilterEndDate(LocalDate filterEndDate) {
        validateDate(filterEndDate);
        if (filterEndDate != null && filterStartDate != null && (filterEndDate.isBefore(filterStartDate) || filterEndDate.isEqual(filterStartDate))) {
            throw new IllegalArgumentException("Дата окончания должна быть позже даты начала");
        }
        this.filterEndDate = filterEndDate;
    }

    // Проверяет, соответствует ли квартира всем установленным фильтрам
    public boolean matches(Apartment apartment, ApartmentManager rentalManager) {
        // Проверяет цену за день
        if (minPrice != null && apartment.getPricePerDay() < minPrice) {
            return false;
        }
        if (maxPrice != null && apartment.getPricePerDay() > maxPrice) {
            return false;
        }

        // Проверяет площадь
        if (minArea != null && apartment.getArea() < minArea) {
            return false;
        }
        if (maxArea != null && apartment.getArea() > maxArea) {
            return false;
        }

        // Проверяет количество комнат
        if (minRooms != null && apartment.getRooms() < minRooms) {
            return false;
        }
        if (maxRooms != null && apartment.getRooms() > maxRooms) {
            return false;
        }

        // Проверяет этаж
        if (minFloor != null && apartment.getFloor() < minFloor) {
            return false;
        }
        if (maxFloor != null && apartment.getFloor() > maxFloor) {
            return false;
        }

        // Проверяет доступность на указанные даты
        if (filterStartDate != null && filterEndDate != null) {
            return rentalManager.isApartmentAvailable(apartment, filterStartDate, filterEndDate);
        }

        return true;
    }

    // Валидирует цену
    private void validatePrice(Integer price) {
        if (price != null) {
            if (price <= 0) {
                throw new IllegalArgumentException("Цена должна быть положительной");
            }
            if (price > MAX_PRICE) {
                throw new IllegalArgumentException("Цена не может быть больше " + MAX_PRICE);
            }
        }
    }

    // Валидирует площадь
    private void validateArea(Double area) {
        if (area != null) {
            if (area <= 0) {
                throw new IllegalArgumentException("Площадь должна быть положительной");
            }
            if (area > MAX_AREA) {
                throw new IllegalArgumentException("Площадь не может быть больше " + MAX_AREA);
            }
        }
    }

    // Валидирует количество комнат
    private void validateRooms(Integer rooms) {
        if (rooms != null) {
            if (rooms <= 0) {
                throw new IllegalArgumentException("Количество комнат должно быть положительным");
            }
            if (rooms > MAX_ROOMS) {
                throw new IllegalArgumentException("Количество комнат не может быть больше " + MAX_ROOMS);
            }
        }
    }

    // Валидирует этаж
    private void validateFloor(Integer floor) {
        if (floor != null) {
            if (floor <= 0) {
                throw new IllegalArgumentException("Этаж должен быть положительным");
            }
            if (floor > MAX_FLOOR) {
                throw new IllegalArgumentException("Этаж не может быть больше " + MAX_FLOOR);
            }
        }
    }

    // Валидирует дату
    private void validateDate(LocalDate date) {
        if (date != null) {
            LocalDate today = LocalDate.now();
            if (date.isBefore(today)) {
                throw new IllegalArgumentException("Дата не может быть раньше сегодняшнего дня");
            }
            LocalDate maxDate = today.plusYears(MAX_YEARS_FROM_TODAY);
            if (date.isAfter(maxDate)) {
                throw new IllegalArgumentException("Дата не может быть позже " + maxDate);
            }
        }
    }
}
