package org.firstinspires.ftc.teamcode.math;

import com.pedropathing.geometry.Pose;

/**
 * Статический класс для передачи позиции робота из Autonomous в TeleOp.
 * Это решает проблему "сброса хединга".
 */
public class PoseStorage {
    public static Pose currentPose = new Pose(8, 8, 0);
}