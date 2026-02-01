package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

@Configurable
public class Hood {
    private Servo servo;

    // === НАСТРОЙКИ ГРАНИЦ ===
    // 0.0 - Максимальный подъем (Верх)
    // 1.0 - Самый низ (Парковка)
    public static double LIMIT_BOTTOM = 1.0;
    public static double LIMIT_TOP = 0.0;

    // Стандартная позиция для стрельбы
    public static double BASE_POS = 0.3;
//
    // Начальный коэффициент (можно менять на лету)
    public static double DEFAULT_K = 0.0005;

    // Порог шума (если ошибка меньше 50 RPM, не дергаемся)
    public static double RPM_THRESHOLD = 50.0;

    // Переменные экземпляра
    private double dynamicBasePos = BASE_POS;
    private double currentK = DEFAULT_K;

    public Hood(HardwareMap hw) {
        servo = hw.get(Servo.class, "hood");
        servo.setPosition(BASE_POS);
    }

    /**
     * Основной метод обновления. Вызывать в loop().
     */
    public void update(double currentRPM, double targetRPM) {
        // Если шутер выключен (цель < 100), ставим худ в базу
        if (targetRPM < 100) {
            servo.setPosition(dynamicBasePos);
            return;
        }

        double error = targetRPM - currentRPM;

        // Фильтр шума (Deadband)
        if (Math.abs(error) < RPM_THRESHOLD) error = 0;

        // Игнорируем перекрут (если обороты ВЫШЕ цели, то error < 0 -> ставим 0)
        // Мы не хотим опускать худ ниже базы.
        if (error < 0) error = 0;

        // Расчет смещения
        double offset = error * currentK;

        // ЛОГИКА НАПРАВЛЕНИЯ:
        // Так как 0.0 - это ВЕРХ, а нам нужно поднять худ при просадке RPM,
        // мы ВЫЧИТАЕМ offset из позиции.
        double targetPos = dynamicBasePos - offset;

        // Безопасное ограничение значений (clip)
        double realMin = Math.min(LIMIT_BOTTOM, LIMIT_TOP); // 0.0
        double realMax = Math.max(LIMIT_BOTTOM, LIMIT_TOP); // 1.0

        double finalPos = Range.clip(targetPos, realMin, realMax);

        servo.setPosition(finalPos);
    }

    // === МЕТОДЫ НАСТРОЙКИ (вызываются из TeleOp) ===

    public void setKCompensation(double newK) {
        // Защита от отрицательных значений
        this.currentK = Math.max(0, newK);
    }

    public void setBasePosition(double pos) {
        double realMin = Math.min(LIMIT_BOTTOM, LIMIT_TOP);
        double realMax = Math.max(LIMIT_BOTTOM, LIMIT_TOP);
        this.dynamicBasePos = Range.clip(pos, realMin, realMax);
    }

    // Прямое управление (если нужно запарковать вручную)
    public void setRawPosition(double pos) {
        servo.setPosition(pos);
    }

    // Геттеры для телеметрии
    public double getK() { return currentK; }
    public double getBasePosition() { return dynamicBasePos; }
    public double getPosition() { return servo.getPosition(); }
}