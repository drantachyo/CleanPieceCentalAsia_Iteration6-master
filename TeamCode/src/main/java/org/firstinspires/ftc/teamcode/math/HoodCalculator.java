package org.firstinspires.ftc.teamcode.math;

import java.util.Map;
import java.util.TreeMap;

public class HoodCalculator {

    // TreeMap автоматически сортирует ключи (дистанцию) по возрастанию
    private final TreeMap<Double, Double> table = new TreeMap<>();

    // Последняя известная позиция (по умолчанию какая-то безопасная, например 0.3)
    private double lastValidPosition = 0.3;

    public HoodCalculator() {
        // === ТАБЛИЦА ЗНАЧЕНИЙ (КАЛИБРОВКА) ===
        // Слева: Дистанция (дюймы или см - выбери одно). Я пишу в дюймах для примера.
        // Справа: Позиция серво (0.0 - 1.0)

        // ПРИМЕРНЫЕ ДАННЫЕ (ЗАМЕНИ НА СВОИ ПОСЛЕ ТЕСТОВ):
        addPoint(0,   0.30); // В упор
        addPoint(24,  0.32); // 60 см
        addPoint(48,  0.35); // 120 см
        addPoint(72,  0.40); // 180 см
        addPoint(96,  0.45); // 240 см
        addPoint(120, 0.50); // 3 метра
    }

    // Метод для добавления точек
    public void addPoint(double distance, double servoPos) {
        table.put(distance, servoPos);
    }

    /**
     * Вычисляет позицию худа по дистанции.
     * @param distance Дистанция до тега (из TagUtils). Если тега нет, передавай -1.
     * @return Позиция серво (0.0 - 1.0)
     */
    public double calculate(double distance) {
        // 1. Если дистанция невалидна (тег потерян), возвращаем последнее значение
        if (distance <= 0) {
            return lastValidPosition;
        }

        double result;

        // 2. Ищем ближайшие точки в таблице
        Map.Entry<Double, Double> low = table.floorEntry(distance);   // Точка "снизу"
        Map.Entry<Double, Double> high = table.ceilingEntry(distance); // Точка "сверху"

        if (low == null && high == null) {
            // Таблица пуста? Возвращаем дефолт
            result = lastValidPosition;
        }
        else if (low == null) {
            // Дистанция меньше самой первой точки -> берем первую
            result = high.getValue();
        }
        else if (high == null) {
            // Дистанция больше самой последней точки -> берем последнюю
            result = low.getValue();
        }
        else {
            // 3. ИНТЕРПОЛЯЦИЯ
            // Формула: y = y1 + (x - x1) * (y2 - y1) / (x2 - x1)
            double x1 = low.getKey();
            double y1 = low.getValue();
            double x2 = high.getKey();
            double y2 = high.getValue();

            if (x1 == x2) {
                result = y1;
            } else {
                result = y1 + (distance - x1) * (y2 - y1) / (x2 - x1);
            }
        }

        // Запоминаем как последнее валидное
        lastValidPosition = result;
        return result;
    }
}