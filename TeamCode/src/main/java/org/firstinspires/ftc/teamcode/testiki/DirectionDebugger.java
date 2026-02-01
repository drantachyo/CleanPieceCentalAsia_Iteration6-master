package org.firstinspires.ftc.teamcode.testiki;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.SimpleTurret;

@TeleOp(name = "DEBUG: Turret Direction", group = "Test")
public class DirectionDebugger extends OpMode {

    private Follower follower;
    private SimpleTurret turret;

    private boolean isRed = true;

    @Override
    public void init() {
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(0, 0, 0));
        turret = new SimpleTurret(hardwareMap);

        telemetry.addLine("DEBUGGER INITIALIZED");
        telemetry.addLine("Press B for RED, X for BLUE");
    }

    @Override
    public void init_loop() {
        if (gamepad1.b) isRed = true;
        if (gamepad1.x) isRed = false;

        turret.setAlliance(isRed);
        telemetry.addData("Selected Alliance", isRed ? "RED" : "BLUE");
        telemetry.update();
    }

    @Override
    public void loop() {
        // Обновляем одометрию
        follower.update();
        double heading = follower.getPose().getHeading();

        // Сброс гироскопа
        if (gamepad1.options) follower.setPose(new Pose(0,0,0));

        // Езда (чтобы крутить робота и проверять компенсацию)
        follower.setTeleOpDrive(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                gamepad1.left_trigger - gamepad1.right_trigger,
                false
        );

        // ТЕСТ ТУРЕЛИ
        boolean active = gamepad2.left_trigger > 0.1;
        double offset = -gamepad2.right_stick_x * 0.3; // Медленная доводка

        // В дебаггере мы передаем null вместо тега, чтобы тестить только Компас
        turret.update(heading, null, active, offset);

        // ТЕЛЕМЕТРИЯ
        telemetry.addData("Robot Heading (Deg)", Math.toDegrees(heading));
        telemetry.addData("Turret Actual Pos (Deg)", Math.toDegrees(turret.getPosition()));

        double targetBase = Math.toDegrees(turret.getTargetBaseAngle());
        double expectedAngle = targetBase - Math.toDegrees(heading) + Math.toDegrees(offset);

        telemetry.addData("--- LOGIC ---", "");
        telemetry.addData("Alliance Base Angle", targetBase);
        telemetry.addData("Manual Offset", Math.toDegrees(offset));
        telemetry.addData("Calculated Target", expectedAngle);

        telemetry.update();
    }
}