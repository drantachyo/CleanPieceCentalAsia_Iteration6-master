package org.firstinspires.ftc.teamcode.math;

import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

public class TagUtils {

    /**
     * Рассчитывает 2D дистанцию (по полу) до тега.
     * Мы берем гипотенузу X (смещение вбок) и Y (дистанция вперед).
     * Высота (Z) игнорируется, чтобы наклон робота не влиял на расчет.
     */
    public static double calculateDistanceToTag(AprilTagDetection detection) {
        if (detection == null || detection.ftcPose == null) return -1.0;

        // ftcPose.x - смещение влево/вправо
        // ftcPose.y - дистанция вперед от камеры
        return Math.hypot(detection.ftcPose.x, detection.ftcPose.y);
    }

    /**
     * Получает полную 3D дистанцию (range) из детекции.
     * Это прямая линия от объектива камеры до центра тега.
     */
    public static double get3DDistance(AprilTagDetection detection) {
        if (detection == null || detection.ftcPose == null) return -1.0;
        return detection.ftcPose.range;
    }
}