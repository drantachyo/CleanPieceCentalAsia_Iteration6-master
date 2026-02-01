package org.firstinspires.ftc.teamcode.testiki;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Claw;
import org.firstinspires.ftc.teamcode.subsystems.Hood;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@TeleOp(name = "FINAL TUNING: Shooter + Hood", group = "Tuning")
public class ShooterTuningTeleOp extends OpMode {

    private Shooter shooter;
    private Intake intake;
    private Claw claw;
    private Hood hood;

    private double targetRPM = 0;
    private double tuningK = Hood.DEFAULT_K;
    private double tuningBasePos = Hood.BASE_POS;

    @Override
    public void init() {
        shooter = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);
        claw = new Claw(hardwareMap);
        hood = new Hood(hardwareMap);

        claw.close();
    }

    @Override
    public void loop() {
        // --- 1. ШУТЕР: УПРАВЛЕНИЕ RPM ---
        if (gamepad1.dpad_up) targetRPM += 100;
        else if (gamepad1.dpad_down) targetRPM -= 100;
        else if (gamepad1.dpad_right) targetRPM += 10;
        else if (gamepad1.dpad_left) targetRPM -= 10;

        if (targetRPM < 0) targetRPM = 0;

        if (gamepad1.a) shooter.setTargetRPM(targetRPM);
        if (gamepad1.b) shooter.setTargetRPM(0);

        // Синхронизация PIDF с константами (для Dashboard)
        shooter.setPIDF(Shooter.kP, Shooter.kI, Shooter.kD, Shooter.kF);

        // --- 2. ХУД: ОБНОВЛЕНИЕ ПАРАМЕТРОВ ---
        // Изменение K_COMPENSATION (Бамперы)
        if (gamepad1.right_bumper) tuningK += 0.00001;
        else if (gamepad1.left_bumper) tuningK -= 0.00001;

        // Изменение Базовой позиции (Правый стик)
        if (Math.abs(gamepad1.right_stick_y) > 0.1) {
            tuningBasePos += (-gamepad1.right_stick_y * 0.005);
        }

        // Применяем настройки и обновляем позицию
        hood.setKCompensation(tuningK);
        hood.setBasePosition(tuningBasePos);
        hood.update(shooter.getCurrentRPM(), targetRPM);

        // --- 3. МЕХАНИЗМЫ ПОДАЧИ ---
        if (gamepad1.right_trigger > 0.3) {
            claw.open();
            intake.intake();
        } else {
            claw.close();
            intake.stop();
        }

        // Обновление железа
        shooter.update();

        // --- 4. ТЕЛЕМЕТРИЯ ---
        telemetry.addData("STATUS", shooter.isReady() ? "READY TO FIRE" : "SPINNING...");
        telemetry.addData("RPM", "Target: %.0f | Current: %.0f", targetRPM, shooter.getCurrentRPM());
        telemetry.addData("RPM Error", (int)(targetRPM - shooter.getCurrentRPM()));

        telemetry.addLine("--- Hood Tuning ---");
        telemetry.addData("K (Sensitivity)", "%.6f", hood.getK());
        telemetry.addData("Base Position", "%.3f", hood.getBasePosition());
        telemetry.addData("Current Servo Pos", "%.3f", hood.getPosition());

        // Визуальный индикатор работы компенсации
        double offset = hood.getBasePosition() - hood.getPosition();
        telemetry.addData("Active Offset", "%.3f (Upwards)", offset);

        telemetry.update();
    }
}