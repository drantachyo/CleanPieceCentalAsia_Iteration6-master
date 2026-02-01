package org.firstinspires.ftc.teamcode.testiki;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.Claw;

@TeleOp(name = "Servo Stopper Tuner", group = "Test")
public class ServoTestTeleOp extends OpMode {
    private Claw claw;
    private double currentPos = 0.0;

    @Override
    public void init() {
        claw = new Claw(hardwareMap);
        // Начинаем с текущего значения "закрыто" из конфига
        currentPos = Claw.CLOSE_POSITION;

        telemetry.addLine("Управление:");
        telemetry.addLine("A - Проверить OPEN_POSITION");
        telemetry.addLine("B - Проверить CLOSE_POSITION");
        telemetry.addLine("D-pad UP/DOWN - Настройка (+/- 0.001)");
        telemetry.update();
    }

    @Override
    public void loop() {
        // 1. Проверка пресетов (кнопки)
        if (gamepad1.a) {
            currentPos = Claw.OPEN_POSITION;
        } else if (gamepad1.b) {
            currentPos = Claw.CLOSE_POSITION;
        }

        // 2. Ручной поиск (стрелки)
        if (gamepad1.dpad_up) {
            currentPos += 0.001;
        } else if (gamepad1.dpad_down) {
            currentPos -= 0.001;
        }

        // Ограничиваем, чтобы не вырвало качалку
        currentPos = Math.max(0, Math.min(1, currentPos));

        // 3. Отправка на серво
        claw.setRawPosition(currentPos);

        // 4. Телеметрия
        telemetry.addData("FINDING POS", "%.3f", currentPos);
        telemetry.addLine("------------------------");
        telemetry.addData("Bylyzar OPEN", Claw.OPEN_POSITION);
        telemetry.addData("Bylyzar CLOSE", Claw.CLOSE_POSITION);
        telemetry.addLine("\nИнструкция:");
        telemetry.addLine("Найди стрелками идеальное положение и вбей его");
        telemetry.addLine("в Bylyzar на телефоне.");

        telemetry.update();
    }
}