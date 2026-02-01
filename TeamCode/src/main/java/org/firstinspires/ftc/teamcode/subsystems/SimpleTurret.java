package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.teamcode.math.MathUtils;
import org.firstinspires.ftc.teamcode.math.PIDFController;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

public class SimpleTurret {
    private final DcMotorEx motor;
    private final PIDFController controller;

    // === УГЛЫ КОРЗИН (ОТНОСИТЕЛЬНО ПЕРЕДА РОБОТА) ===
    // Если 0 гироскопа смотрит на противника:
    // RED (справа-сзади): -135 градусов
    // BLUE (слева-сзади): +135 градусов
    public static double RED_BASKET_ANGLE = Math.toRadians(-135);
    public static double BLUE_BASKET_ANGLE = Math.toRadians(135);

    private double currentBasketAngle = RED_BASKET_ANGLE;

    // Лимиты (подстрой под механику!)
    public static double LIMIT_MIN = Math.toRadians(-90);
    public static double LIMIT_MAX = Math.toRadians(90);

    public static double TICKS_PER_RADIAN = 205;

    public static double kP = 2.0, kI = 0.0, kD = 0.05;

    public SimpleTurret(HardwareMap hw) {
        motor = hw.get(DcMotorEx.class, "turret");
        motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        controller = new PIDFController(kP, kI, kD, 0, 0);
    }

    // Выбор альянса (вызывать в init)
    public void setAlliance(boolean isRed) {
        this.currentBasketAngle = isRed ? RED_BASKET_ANGLE : BLUE_BASKET_ANGLE;
    }

    /**
     * @param robotHeading Текущий гироскоп (0 = вперед на противника)
     * @param tag Тег (если виден)
     * @param isActive Режим прицеливания (L Trigger)
     * @param manualOffset Смещение стиком
     */
    public void update(double robotHeading, AprilTagDetection tag, boolean isActive, double manualOffset) {
        if (!isActive) {
            moveTurretTo(0); // Парковка
            return;
        }

        double targetTurretPos;

        // 1. Если видим тег -> Жесткий лок
        if (tag != null) {
            double currentPos = getPosition();
            double bearing = Math.toRadians(tag.ftcPose.bearing);
            targetTurretPos = currentPos - bearing;
        }
        // 2. Если не видим -> Компас (База - Хединг + Стик)
        else {
            double relativeAngle = currentBasketAngle - robotHeading + manualOffset;
            targetTurretPos = MathUtils.normalizeAngle(relativeAngle);
        }

        moveTurretTo(targetTurretPos);
    }

    private void moveTurretTo(double targetPos) {
        targetPos = Range.clip(targetPos, LIMIT_MIN, LIMIT_MAX);
        double power = controller.calculate(targetPos - getPosition());

        // Soft Limits
        if (getPosition() >= LIMIT_MAX && power > 0) power = 0;
        if (getPosition() <= LIMIT_MIN && power < 0) power = 0;

        motor.setPower(power);
    }

    public double getPosition() {
        return motor.getCurrentPosition() / TICKS_PER_RADIAN;
    }

    public double getTargetBaseAngle() { return currentBasketAngle; }
}