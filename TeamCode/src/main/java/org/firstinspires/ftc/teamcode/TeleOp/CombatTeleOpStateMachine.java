package org.firstinspires.ftc.teamcode.TeleOp;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.math.HoodCalculator;
import org.firstinspires.ftc.teamcode.math.MathUtils;
import org.firstinspires.ftc.teamcode.math.PIDFController;
import org.firstinspires.ftc.teamcode.math.TagUtils;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.*;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@TeleOp(name = "Combat TeleOp: FINAL FULL", group = "Combat")
public class CombatTeleOpStateMachine extends OpMode {

    // --- ПОДСИСТЕМЫ ---
    private Follower follower;
    private SimpleTurret turret;
    private Shooter shooter;
    private Intake intake;
    private Vision vision;
    private Hood hood;
    private Claw claw;

    // --- МАТЕМАТИКА И ПОМОЩНИКИ ---
    private HoodCalculator hoodCalculator;
    private PIDFController chassisTurnPID;

    // --- ЛОГИКА ПОВОРОТА ШАССИ (SNAP TO ANGLE) ---
    private boolean isAutoTurning = false;
    private double targetChassisAngle = 0;

    // --- ПЕРЕМЕННЫЕ СОСТОЯНИЯ ---
    public enum RobotState {
        IDLE,       // Покой
        INTAKE,     // Сбор
        OUTTAKE,    // Обратный ход интейка
        TARGETING,  // Раскрутка + Прицеливание
        SHOOTING    // Огонь
    }
    private RobotState currentState = RobotState.IDLE;

    // --- НАСТРОЙКИ ---
    private boolean isRedAlliance = true;
    private int targetTagId = 1;

    @Override
    public void init() {
        // 1. Инициализация Pedro Follower
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(0, 0, 0));

        // 2. Инициализация Механизмов
        turret = new SimpleTurret(hardwareMap);
        shooter = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);
        vision = new Vision(hardwareMap);
        hood = new Hood(hardwareMap);
        claw = new Claw(hardwareMap);

        // 3. Инициализация Математики
        hoodCalculator = new HoodCalculator();
        // PID для поворота корпуса (kP=1.5, kD=0.1 - подбирай под свой вес)
        chassisTurnPID = new PIDFController(1.5, 0.0, 0.1, 0.0, 0.0);

        // Стартовое положение
        claw.close();

        telemetry.addLine("Initialized.");
        telemetry.addLine("Select Alliance: [B] RED / [X] BLUE");
        telemetry.update();
    }

    @Override
    public void init_loop() {
        // Выбор альянса
        if (gamepad1.b) {
            isRedAlliance = true;
            targetTagId = 1; // ID Красной корзины
        }
        if (gamepad1.x) {
            isRedAlliance = false;
            targetTagId = 2; // ID Синей корзины
        }

        turret.setAlliance(isRedAlliance);

        telemetry.addData("Selected Alliance", isRedAlliance ? "RED" : "BLUE");
        telemetry.addData("Target Tag ID", targetTagId);
        telemetry.update();
    }

    @Override
    public void start() {
        follower.startTeleopDrive();
    }

    @Override
    public void loop() {
        // --- 1. ЧТЕНИЕ ДАННЫХ ---
        follower.update();
        double heading = follower.getPose().getHeading();
        AprilTagDetection tag = vision.getTarget(targetTagId);

        // Вычисление дистанции и угла худа
        double dist = -1;
        if (tag != null) {
            dist = TagUtils.calculateDistanceToTag(tag); // Из твоего класса TagUtils
        }
        double calculatedHoodPos = hoodCalculator.calculate(dist);

        // --- 2. УПРАВЛЕНИЕ ---
        handleChassis(heading);       // Езда + Повороты
        handleStateTransitions();     // Переключение режимов
        executeState(heading, tag, calculatedHoodPos); // Исполнение механизмов

        // --- 3. ТЕЛЕМЕТРИЯ ---
        telemetry.addData("State", currentState);
        telemetry.addData("Dist", "%.1f", dist);
        telemetry.addData("Hood Target", "%.3f", calculatedHoodPos);
        telemetry.addData("Shooter RPM", (int)shooter.getCurrentRPM());
        telemetry.addData("Heading", Math.toDegrees(heading));
        telemetry.addData("AutoTurn", isAutoTurning ? "ON" : "OFF");
        telemetry.update();
    }

    // ==========================================
    // ЛОГИКА СТЕЙТ МАШИНЫ
    // ==========================================
    private void handleStateTransitions() {
        boolean aimBtn = gamepad2.left_trigger > 0.1;
        boolean fireBtn = gamepad2.right_trigger > 0.1;
        boolean intakeBtn = gamepad2.b;
        boolean outtakeBtn = gamepad2.dpad_down;

        // 1. Удержание стрельбы (Latching)
        // Если мы уже стреляем и кнопки зажаты — не выходим
        if (currentState == RobotState.SHOOTING) {
            if (aimBtn && fireBtn) return;
        }

        // 2. Переходы по приоритету
        if (aimBtn && fireBtn && shooter.isReady()) {
            currentState = RobotState.SHOOTING;
        }
        else if (aimBtn) {
            currentState = RobotState.TARGETING;
        }
        else if (outtakeBtn) {
            currentState = RobotState.OUTTAKE;
        }
        else if (intakeBtn) {
            currentState = RobotState.INTAKE;
        }
        else {
            currentState = RobotState.IDLE;
        }
    }

    private void executeState(double heading, AprilTagDetection tag, double hoodPos) {
        // Ручная доводка турели правым стиком
        double turretOffset = -gamepad2.right_stick_x * 0.3;

        switch (currentState) {
            case IDLE:
                shooter.setTargetRPM(0);
                intake.stop();
                claw.close();
                hood.update(shooter.getCurrentRPM(), 0); // Худ паркуется
                turret.update(heading, null, false, 0);  // Турель паркуется
                break;

            case INTAKE:
                shooter.setTargetRPM(0);
                hood.update(shooter.getCurrentRPM(), 0);
                intake.intake();
                claw.close();
                turret.update(heading, null, false, 0);
                break;

            case OUTTAKE:
                shooter.setTargetRPM(0);
                hood.update(shooter.getCurrentRPM(), 0);
                intake.outtake(); // Обратный ход
                claw.close();
                turret.update(heading, null, false, 0);
                break;

            case TARGETING:
                shooter.setTargetRPM(3500);
                intake.stop();
                claw.close();

                // При раскрутке худ лежит в 0 (как ты просил)
                hood.update(shooter.getCurrentRPM(), 0);

                // Турель активно ищет цель
                turret.update(heading, tag, true, turretOffset);
                break;

            case SHOOTING:
                shooter.setTargetRPM(3500);

                // Худ поднимается на расчетный угол (hoodPos)
                hood.setBasePosition(hoodPos);
                hood.update(shooter.getCurrentRPM(), 3500);

                // Турель держит цель
                turret.update(heading, tag, true, turretOffset);

                // Выстрел!
                claw.open();     // Единственное место, где открыта клешня
                intake.intake(); // Толкаем кольцо
                break;
        }
    }

    // ==========================================
    // ЛОГИКА ШАССИ (Snap to Angle + Slow Mode)
    // ==========================================
    private void handleChassis(double currentHeading) {
        // 1. Сброс гироскопа (Options)
        if (gamepad1.options) {
            follower.setPose(new Pose(0, 0, 0));
            isAutoTurning = false;
        }

        // 2. Экстренный тормоз (B)
        if (gamepad1.b) {
            follower.setTeleOpDrive(0, 0, 0, false);
            isAutoTurning = false;
            return;
        }

        // 3. Проверка вмешательства (Курки поворота)
        double turnInput = gamepad1.left_trigger - gamepad1.right_trigger;
        if (Math.abs(turnInput) > 0.05) {
            isAutoTurning = false;
        }

        // 4. Кнопки Snap-to-Angle (Dpad)
        if (gamepad1.dpad_up) {
            isAutoTurning = true;
            targetChassisAngle = 0; // Вперед
        }
        if (gamepad1.dpad_left) {
            isAutoTurning = true;
            targetChassisAngle = Math.toRadians(90); // Влево
        }
        if (gamepad1.dpad_right) {
            isAutoTurning = true;
            targetChassisAngle = Math.toRadians(-90); // Вправо
        }
        if (gamepad1.dpad_down) {
            isAutoTurning = true;
            targetChassisAngle = Math.toRadians(180); // Назад
        }

        // 5. Расчет поворота
        double finalTurnPower;
        if (isAutoTurning) {
            // PID
            double error = MathUtils.normalizeAngle(targetChassisAngle - currentHeading);
            finalTurnPower = chassisTurnPID.calculate(error);
        } else {
            // Ручной (Cubic)
            finalTurnPower = cubic(turnInput);
        }

        // 6. Slow Mode (Right Bumper)
        double speedMult = gamepad1.right_bumper ? 0.3 : 1.0;

        double drive = cubic(-gamepad1.left_stick_y) * speedMult;
        double strafe = cubic(-gamepad1.left_stick_x) * speedMult;
        double turn = finalTurnPower * speedMult;

        follower.setTeleOpDrive(drive, strafe, turn, false);
    }

    // Математика для плавности стиков
    private double cubic(double input) {
        return Math.pow(input, 3);
    }
}