//package org.firstinspires.ftc.teamcode.pedro.examples.frog.tests;
//
//import com.pedropathing.follower.Follower;
//import com.pedropathing.follower.ManualDrive;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//
//import org.firstinspires.ftc.teamcode.pedro.Constants;
//import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.LimeLightAprilTag;
//
//@TeleOp(name = "Drivetrain + LL Aim Only")
//public class LLTest extends OpMode {
//
//    private Follower follower;
//    private Limelight3A limelight;
//    private LimeLightAprilTag aprilTagTracker;
//
//    private boolean slowMode = false;
//    private boolean lastLStickButton = false;
//
//    @Override
//    public void init() {
//        follower = Constants.create(hardwareMap);
//
//        limelight = hardwareMap.get(Limelight3A.class, "limelight");
//        limelight.pipelineSwitch(0);
//        limelight.start();
//
//        aprilTagTracker = new LimeLightAprilTag(
//                limelight,
//                LimeLightAprilTag.Cluster.BLUE_AUDIENCE,
//                LimeLightAprilTag.Cluster.BLUE_OPPOSITE
//        );
//    }
//
//    @Override
//    public void loop() {
//        aprilTagTracker.update();
//
//        if (gamepad1.left_stick_button && !lastLStickButton) {
//            slowMode = !slowMode;
//        }
//        lastLStickButton = gamepad1.left_stick_button;
//
//        double forward = Math.signum(-gamepad1.left_stick_y) * Math.pow(Math.abs(gamepad1.left_stick_y), 1.25);
//        double strafe  = Math.signum(-gamepad1.left_stick_x) * Math.pow(Math.abs(gamepad1.left_stick_x), 1.25);
//        double turn    = Math.signum(-gamepad1.right_stick_x) * Math.pow(Math.abs(gamepad1.right_stick_x), 1.25);
//
//        if (slowMode) {
//            forward = -gamepad1.left_stick_y * 0.25;
//            strafe  = -gamepad1.left_stick_x * 0.25;
//            turn    = -gamepad1.right_stick_x * 0.25;
//        }
//
//        if (gamepad1.a) {
//            turn = -aprilTagTracker.getAimTurn(follower.pose().heading());
//            follower.manual(forward, strafe, turn);
//        } else {
//            aprilTagTracker.resetAim();
//            ManualDrive.driveOrHold(follower, forward, strafe, turn);
//        }
//
//        follower.update();
//
//        telemetry.addData("Slow Mode", slowMode);
//        telemetry.addData("Active Cluster", aprilTagTracker.getActiveClusterName());
//        telemetry.addData("Visible Tags", aprilTagTracker.getVisibleTags());
//        telemetry.addData("Tag Center X (deg)", "%.2f", aprilTagTracker.getCenterX());
//        telemetry.addData("Robot Heading (rad)", "%.2f", follower.pose().heading());
//        telemetry.update();
//    }
//
//    @Override
//    public void stop() {
//        if (limelight != null) {
//            limelight.stop();
//        }
//    }
//}
//
