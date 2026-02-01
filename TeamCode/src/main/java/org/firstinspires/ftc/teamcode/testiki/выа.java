package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.math.TagUtils;
import org.firstinspires.ftc.teamcode.subsystems.*;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@TeleOp(name = "TUNING: Hood Calibrator", group = "Test")
public class HoodTuner extends OpMode {

    private SimpleTurret turret;
    private Shooter shooter;
    private Intake intake;
    private Vision vision;
    private Hood hood;
    private Claw claw;

    private double testServoPos = 0.35; // Стартовая позиция

    @Override
    public void init() {
        turret = new SimpleTurret(hardwareMap);
        shooter = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);
        vision = new Vision(hardwareMap);
        hood = new Hood(hardwareMap);
        claw = new Claw(hardwareMap);
        claw.close();
    }

    @Override
    public void loop() {
        // 1. Ручная настройка серво (стики медленные)
        if (Math.abs(gamepad2.right_stick_y) > 0.1) {
            testServoPos += -gamepad2.right_stick_y * 0.001;
        }

        // Прямая установка позиции (без адаптива, чтобы понять чистый угол)
        hood.setRawPosition(testServoPos);

        // 2. Стрельба
        if (gamepad2.right_trigger > 0.1) {
            shooter.setTargetRPM(3500);
            if (shooter.isReady()) {
                intake.intake();
                claw.open();
            }
        } else {
            shooter.setTargetRPM(0);
            intake.stop();
            claw.close();
        }

        // 3. Видим дистанцию
        AprilTagDetection tag = vision.getAnyTarget(); // Берем любой тег
        double dist = -1;
        if (tag != null) {
            dist = TagUtils.calculateDistanceToTag(tag);
        }

        // Турель паркуем или даем управлять (если нужно)
        turret.update(0, tag, gamepad2.left_trigger > 0.1, 0);

        telemetry.addLine("=== CALIBRATION MODE ===");
        telemetry.addData("DISTANCE (Write this)", "%.1f", dist);
        telemetry.addData("SERVO POS (Write this)", "%.4f", testServoPos);
        telemetry.addLine("\nControls:");
        telemetry.addLine("GP2 R-Stick Y: Adjust Hood");
        telemetry.addLine("GP2 R-Trigger: Shoot");
        telemetry.update();
    }
}