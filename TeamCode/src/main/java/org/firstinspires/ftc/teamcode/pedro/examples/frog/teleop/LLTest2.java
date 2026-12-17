//package org.firstinspires.ftc.teamcode.pedro.examples.frog.teleop;
//
//import com.pedropathing.follower.Follower;
//import com.pedropathing.follower.ManualDrive;
//import com.pedropathing.ivy.Command;
//import com.pedropathing.ivy.Scheduler;
//import com.pedropathing.math.Pose;
//import com.pedropathing.paths.Path;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.util.RobotLog;
//
//import org.firstinspires.ftc.teamcode.pedro.Constants;
//import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.LimeLightAprilTag3D;
//import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.ServoSubclass;
//import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.ShooterSubclass;
//import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.TransferSubclass;
//
//import static com.pedropathing.api.Paths.line;
//import static org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.ShootSequence.rapidFire4;
//
//@TeleOp(name = "5.7 LL 3D Testing")
//public class AnthonyLLTest3D extends OpMode {
//
//    private Follower follower;
//    private ShooterSubclass shooter;
//    private TransferSubclass transfer;
//    private ServoSubclass servo;
//
//    private Limelight3A limelight;
//    private LimeLightAprilTag3D aprilTagTracker;
//
//    private Command activeShootCommand = null;
//    private boolean lastShootButton = false;
//    private boolean holdServoToggled = false;
//    private boolean lastRB = false;
//    private boolean rampServoToggled = false;
//    private boolean lastYButtonPressed = false;
//    private boolean lastDpadUp = false;
//    private boolean lastDpadDown = false;
//    private boolean lastA = false;
//    private boolean lastB = false;
//
//    private Pose savedPose = null;
//    private Pose savedPose2 = null;
//    private boolean weaverDriving = false;
//    private boolean hasRumbled = false;
//
//    private boolean lastUp = false;
//    private boolean lastDown = false;
//    private boolean lastDpadLeft = false;
//    private boolean lastDpadRight = false;
//    private boolean LStickButtonToggle = false;
//    private boolean lastLStickButton = false;
//
//    @Override
//    public void init() {
//        Scheduler.reset();
//        follower = Constants.create(hardwareMap);
//
//        shooter = new ShooterSubclass();
//        transfer = new TransferSubclass();
//        servo = new ServoSubclass();
//
//        shooter.init(hardwareMap);
//        transfer.init(hardwareMap);
//        servo.init(hardwareMap);
//
//        limelight = hardwareMap.get(Limelight3A.class, "limelight");
//        limelight.pipelineSwitch(0);
//        limelight.start();
//
//        aprilTagTracker = new LimeLightAprilTag3D(
//                limelight,
//                LimeLightAprilTag3D.Cluster.BLUE_AUDIENCE,
//                LimeLightAprilTag3D.Cluster.BLUE_OPPOSITE
//        );
//    }
//
//    @Override
//    public void loop() {
//        aprilTagTracker.update(follower.pose().heading());
//
//        if (gamepad1.dpad_left && !lastDpadLeft) {
//            savedPose = follower.pose();
//        }
//        lastDpadLeft = gamepad1.dpad_left;
//
//        if (gamepad1.dpad_up && !lastUp) {
//            savedPose2 = follower.pose();
//        }
//        lastUp = gamepad1.dpad_up;
//
//        if (gamepad1.dpad_right && !lastDpadRight && savedPose != null) {
//            Pose currentPose = follower.pose();
//            if (Math.hypot(savedPose.x() - currentPose.x(), savedPose.y() - currentPose.y()) > 0.5) {
//                Path path = line(currentPose, savedPose).linear(currentPose, savedPose);
//                follower.follow(path);
//                weaverDriving = true;
//            }
//        }
//        lastDpadRight = gamepad1.dpad_right;
//
//        if (gamepad1.dpad_down && !lastDown && savedPose2 != null) {
//            Pose currentPose = follower.pose();
//            if (Math.hypot(savedPose2.x() - currentPose.x(), savedPose2.y() - currentPose.y()) > 0.5) {
//                Path path = line(currentPose, savedPose2).linear(currentPose, savedPose2);
//                follower.follow(path);
//                weaverDriving = true;
//            }
//        }
//        lastDown = gamepad1.dpad_down;
//
//        if (weaverDriving) {
//            if (!follower.isBusy()
//                    || Math.abs(gamepad1.left_stick_y) > 0.1
//                    || Math.abs(gamepad1.left_stick_x) > 0.1
//                    || Math.abs(gamepad1.right_stick_x) > 0.1) {
//                weaverDriving = false;
//            }
//        }
//
//        if (gamepad1.left_stick_button && !lastLStickButton) {
//            LStickButtonToggle = !LStickButtonToggle;
//        }
//        lastLStickButton = gamepad1.left_stick_button;
//
//        if (!weaverDriving) {
//            double forward = Math.signum(-gamepad1.left_stick_y) * Math.pow(Math.abs(gamepad1.left_stick_y), 1.25);
//            double strafe = Math.signum(-gamepad1.left_stick_x) * Math.pow(Math.abs(gamepad1.left_stick_x), 1.25);
//            double turn = Math.signum(-gamepad1.right_stick_x) * Math.pow(Math.abs(gamepad1.right_stick_x), 1.25);
//
//            if (LStickButtonToggle) {
//                forward = -gamepad1.left_stick_y * 0.25;
//                strafe = -gamepad1.left_stick_x * 0.25;
//                turn = -gamepad1.right_stick_x * 0.25;
//            }
//
//            if (gamepad1.a) {
//                turn = aprilTagTracker.getAimTurn(follower.pose().heading());
//                follower.manual(forward, strafe, turn);
//            } else {
//                aprilTagTracker.resetAim();
//                ManualDrive.driveOrHold(follower, forward, strafe, turn);
//            }
//        }
//
//        follower.update();
//
//        boolean isShootingSequenceRunning = (activeShootCommand != null && activeShootCommand.isScheduled());
//        boolean shootButtonPressed = gamepad1.b;
//
//        if (shootButtonPressed && !lastShootButton) {
//            if (isShootingSequenceRunning) {
//                Scheduler.cancel(activeShootCommand);
//                shooter.shooterOff();
//                transfer.transferOff();
//                servo.servoBlock();
//                holdServoToggled = false;
//                isShootingSequenceRunning = false;
//            } else {
//                activeShootCommand = rapidFire4(ShooterSubclass.targetRPM, shooter, transfer, servo);
//                Scheduler.schedule(activeShootCommand);
//                isShootingSequenceRunning = true;
//            }
//        }
//        lastShootButton = shootButtonPressed;
//
//        if (!isShootingSequenceRunning) {
//            if (gamepad1.x) {
//                transfer.transferShoot();
//            } else if (gamepad1.left_trigger > 0.05) {
//                transfer.setTransferPower(gamepad1.left_trigger);
//            } else if (gamepad1.left_bumper) {
//                transfer.transferReverse();
//            } else {
//                transfer.transferOff();
//            }
//
//            if (gamepad1.right_trigger > 0.05) {
//                shooter.shooterOn(ShooterSubclass.targetRPM);
//                if (shooter.isAtVelocity(ShooterSubclass.targetRPM) && !hasRumbled) {
//                    gamepad1.rumble(500);
//                    hasRumbled = true;
//                }
//            } else {
//                shooter.shooterOff();
//                hasRumbled = false;
//            }
//
//            if (gamepad1.right_bumper && !lastRB) {
//                holdServoToggled = !holdServoToggled;
//            }
//            if (holdServoToggled) {
//                servo.servoShoot();
//            } else {
//                servo.servoBlock();
//            }
//
//            if (gamepad1.y && !lastYButtonPressed) {
//                rampServoToggled = !rampServoToggled;
//                if (rampServoToggled) {
//                    servo.servoUp();
//                } else {
//                    servo.servoDown();
//                }
//            }
//
//            if (gamepad1.right_stick_y < -0.15 && gamepad1.share) {
//                servo.rampServoIncrementUp();
//            } else if (gamepad1.right_stick_y > 0.15 && gamepad1.share) {
//                servo.rampServoIncrementDown();
//            }
//        }
//        lastRB = gamepad1.right_bumper;
//        lastYButtonPressed = gamepad1.y;
//
//        shooter.update();
//
//        if (gamepad2.start) {
//            if (gamepad2.dpad_up && !lastDpadUp) ShooterSubclass.adjustTargetRPM(5);
//            if (gamepad2.dpad_down && !lastDpadDown) ShooterSubclass.adjustTargetRPM(-5);
//        }
//        lastDpadUp = gamepad2.dpad_up;
//        lastDpadDown = gamepad2.dpad_down;
//
//        if (gamepad2.a && !lastA) ShooterSubclass.setTargetRPM(3300);
//        if (gamepad2.b && !lastB) ShooterSubclass.setTargetRPM(3500);
//        lastA = gamepad2.a;
//        lastB = gamepad2.b;
//
//        Scheduler.execute();
//
//        double shooterAmps = shooter.getAmps();
//        telemetry.addData("Sequence Active", isShootingSequenceRunning);
//        telemetry.addData("Shooter Amps", shooterAmps);
//        RobotLog.ii("AmpLog", "RPM: %.1f | Amps: %.2f", shooter.getRPM(), shooterAmps);
//
//        telemetry.addData("Target RPM", ShooterSubclass.targetRPM);
//        telemetry.addData("Actual RPM", shooter.getRPM());
//        telemetry.addData("RPM Error", ShooterSubclass.targetRPM - shooter.getRPM());
//        telemetry.addData("Servo Pos", servo.getHoldPosition());
//
//        telemetry.addData("x", follower.pose().x());
//        telemetry.addData("y", follower.pose().y());
//        telemetry.addData("heading", follower.pose().heading());
//
//        telemetry.addData("Active Cluster", aprilTagTracker.getActiveClusterName());
//        telemetry.addData("3D Pose Valid", aprilTagTracker.hasValidPose());
//        telemetry.addData("Distance to Hive (m)", aprilTagTracker.getDistanceMeters());
//        telemetry.addData("Aim Error (deg)", aprilTagTracker.getLastErrorDeg());
//        telemetry.addData("Visible Tags Count", aprilTagTracker.getVisibleTags());
//
//        telemetry.update();
//    }
//
//    @Override
//    public void stop() {
//        Scheduler.reset();
//        if (limelight != null) {
//            limelight.stop();
//        }
//    }
//}
//
//
//
//
//
