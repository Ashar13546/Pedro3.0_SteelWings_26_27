package org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LimeLightAprilTag {

    public enum Cluster {
        RED_OPPOSITE(30, 31, 32, 33),
        RED_AUDIENCE(34, 35, 36, 37),
        BLUE_AUDIENCE(38, 39, 40, 41),
        BLUE_OPPOSITE(42, 43, 44, 45);

        private final Set<Integer> tagIds = new HashSet<>();

        Cluster(int... ids) {
            for (int id : ids) {
                tagIds.add(id);
            }
        }

        public boolean contains(int id) {
            return tagIds.contains(id);
        }
    }

    private final Limelight3A limelight;
    private final Cluster[] clusters;

    private Cluster activeCluster = null;
    private double centerX = 0;
    private double centerY = 0;
    private int visibleTags = 0;
    private Double lockedHeading = null;

    public LimeLightAprilTag(Limelight3A limelight, Cluster... clusters) {
        this.limelight = limelight;
        this.clusters = clusters;
    }

    public void update() {
        activeCluster = null;
        centerX = 0;
        centerY = 0;
        visibleTags = 0;

        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) return;

        List<LLResultTypes.FiducialResult> detections = result.getFiducialResults();
        if (detections == null) return;

        double bestArea = 0;

        for (Cluster cluster : clusters) {
            double totalX = 0;
            double totalY = 0;
            double maxArea = 0;
            int count = 0;

            for (LLResultTypes.FiducialResult detection : detections) {
                int id = detection.getFiducialId();
                if (!cluster.contains(id)) continue;

                totalX += detection.getTargetXDegrees();
                totalY += detection.getTargetYDegrees();
                if (detection.getTargetArea() > maxArea) {
                    maxArea = detection.getTargetArea();
                }
                count++;
            }

            if (count > 0 && maxArea >= bestArea) {
                bestArea = maxArea;
                activeCluster = cluster;
                visibleTags = count;
                centerX = totalX / count;
                centerY = totalY / count;
            }
        }
    }

    public double getAimTurn(double currentHeading) {
        if (hasCluster()) {
            lockedHeading = currentHeading - Math.toRadians(centerX);
        }

        if (lockedHeading == null) return 0;

        double error = lockedHeading - currentHeading;
        while (error > Math.PI) error -= 2 * Math.PI;
        while (error < -Math.PI) error += 2 * Math.PI;

        if (Math.abs(error) > Math.toRadians(1.0)) {
            return error * 1.2;
        }
        return 0;
    }

    public void resetAim() {
        lockedHeading = null;
    }

    public boolean hasCluster() {
        return visibleTags > 0;
    }

    public String getActiveClusterName() {
        return activeCluster != null ? activeCluster.name() : "NONE";
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public int getVisibleTags() {
        return visibleTags;
    }
}
