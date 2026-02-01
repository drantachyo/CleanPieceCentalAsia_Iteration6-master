package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.*;

import java.util.List;

public class Vision {
    private AprilTagProcessor aprilTag;
    private VisionPortal portal;

    public Vision(HardwareMap hw) {
        aprilTag = new AprilTagProcessor.Builder().build();

        portal = new VisionPortal.Builder()
                .setCamera(hw.get(WebcamName.class, "Webcam"))
                .addProcessor(aprilTag)
                .build();
    }

    // Возвращает любой видимый тег (приоритет можно настроить)
    public AprilTagDetection getAnyTarget() {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        if (detections == null) return null;
        for (AprilTagDetection d : detections) {
            if (d.metadata != null) return d; // Возвращаем первый валидный тег
        }
        return null;
    }

    public AprilTagDetection getTarget(int id) {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        if (detections == null) return null;
        for (AprilTagDetection d : detections) {
            if (d.id == id && d.metadata != null) return d;
        }
        return null;
    }

    public void stop() {
        if (portal != null) {
            portal.close();
        }
    }
}