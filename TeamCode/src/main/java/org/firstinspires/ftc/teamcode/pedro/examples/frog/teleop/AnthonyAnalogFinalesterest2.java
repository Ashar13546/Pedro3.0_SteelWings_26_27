package org.firstinspires.ftc.teamcode.pedro.examples.frog.teleop;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.skeletonarmy.marrow.weaver.HeadingPolicy;
import com.skeletonarmy.marrow.weaver.PathConfig;
import com.skeletonarmy.marrow.weaver.PathResult;
import com.skeletonarmy.marrow.weaver.PedroPathingConverter;
import com.skeletonarmy.marrow.weaver.Weaver;
import com.skeletonarmy.marrow.zones.PolygonZone;
import com.skeletonarmy.marrow.zones.Zone;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.PoseStorage;
import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.ServoSubclass;
import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.ShooterSubclass;
import org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.TransferSubclass;

import static org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses.ShootSequence.rapidFire4;

@TeleOp(name = "6.1 Weaver Fix")

public class AnthonyAnalogFinalesterest2 extends OpMode {
    private Follower follower;
    private ShooterSubclass shooter;
    private TransferSubclass transfer;
    private ServoSubclass servo;
    private Command activeShootCommand = null;
    private boolean lastShootButton = false;
    private boolean holdServoToggled = false;
    private boolean lastRB = false;
    private boolean rampServoToggled = false;
    private boolean lastYButtonPressed = false;
    private boolean lastDpadUp = false;
    private boolean lastDpadDown = false;
    private boolean lastA = false;
    private boolean lastB = false;
    private Pose savedPose = new Pose(83.0, 120.0, Math.toRadians(95));
    private Pose savedPose2 = new Pose(83.0, 24.0, Math.toRadians(265));
    private boolean weaverDriving = false;
    private boolean hasRumbled = false;
    private boolean lastUp = false;
    private boolean lastDown = false;
    private boolean lastDpadLeft = false;
    private boolean lastDpadRight = false;
    private boolean LStickButtonToggle = false;
    private boolean lastLStickButton = false;

    private final Zone hiveAudience = new PolygonZone(PedroPathingConverter.toPoint(new Pose(72.0, 48.26)), 38.95, 1.98);
    private final Zone hiveRear = new PolygonZone(PedroPathingConverter.toPoint(new Pose(72.0, 95.74)), 38.95, 1.98);


    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(PoseStorage.currentPose);
        follower.update();
        Weaver.setConfig(new PathConfig().robotWidth(18.0).robotHeight(18.0).clearance(5.0)
        );

        shooter = new ShooterSubclass();
        transfer = new TransferSubclass();
        servo = new ServoSubclass();

        shooter.init(hardwareMap);
        transfer.init(hardwareMap);
        servo.init(hardwareMap);
    }

    @Override
    public void loop() {
        if (gamepad1.dpad_left && !lastDpadLeft) {
            savedPose = follower.pose();
        }
        lastDpadLeft = gamepad1.dpad_left;

        if (gamepad1.dpad_up && !lastUp) {
            savedPose2 = follower.pose();
        }
        lastUp = gamepad1.dpad_up;

        if (gamepad1.dpad_right && !lastDpadRight && savedPose != null) {
            driveToSavedPose(savedPose);
        }
        lastDpadRight = gamepad1.dpad_right;

        if (gamepad1.dpad_down && !lastDown && savedPose2 != null) {
            driveToSavedPose(savedPose2);
        }
        lastDown = gamepad1.dpad_down;

        if (weaverDriving) {
            if (!follower.isBusy() || Math.abs(gamepad1.left_stick_y) > 0.1 || Math.abs(gamepad1.left_stick_x) > 0.1 || Math.abs(gamepad1.right_stick_x) > 0.1) {
                weaverDriving = false;
            }
        }

        if (gamepad1.left_stick_button && !lastLStickButton) {
            LStickButtonToggle = !LStickButtonToggle;
        }
        lastLStickButton = gamepad1.left_stick_button;

        if (!weaverDriving) {
            if (!LStickButtonToggle) {
                ManualDrive.driveOrHold(
                        follower,
                        Math.signum(-gamepad1.left_stick_y) * Math.pow(Math.abs(gamepad1.left_stick_y), 1.25),
                        Math.signum(-gamepad1.left_stick_x) * Math.pow(Math.abs(gamepad1.left_stick_x), 1.25),
                        Math.signum(-gamepad1.right_stick_x) * Math.pow(Math.abs(gamepad1.right_stick_x), 1.25)
                );

            } else {
                ManualDrive.driveOrHold(
                        follower,
                        (-gamepad1.left_stick_y * 0.25),
                        (-gamepad1.left_stick_x * 0.25),
                        (-gamepad1.right_stick_x * 0.25)
                );
            }
        }

        follower.update();

        boolean isShootingSequenceRunning = (activeShootCommand != null && activeShootCommand.isScheduled());
        boolean shootButtonPressed = gamepad1.b;

        if (shootButtonPressed && !lastShootButton) {
            if (isShootingSequenceRunning) {
                Scheduler.cancel(activeShootCommand);
                shooter.shooterOff();
                transfer.transferOff();
                servo.servoBlock();
                holdServoToggled = false;
                isShootingSequenceRunning = false;
            } else {
                activeShootCommand = rapidFire4(ShooterSubclass.targetRPM, shooter, transfer, servo);
                Scheduler.schedule(activeShootCommand);
                isShootingSequenceRunning = true;
            }
        }
        lastShootButton = shootButtonPressed;

        if (!isShootingSequenceRunning) {
            if (gamepad1.x) {
                transfer.transferShoot();
            } else if (gamepad1.left_trigger > 0.05) {
                transfer.setTransferPower(gamepad1.left_trigger);
            } else if (gamepad1.left_bumper) {
                transfer.transferReverse();
            } else {
                transfer.transferOff();
            }

            if (gamepad1.right_trigger > 0.05) {
                shooter.shooterOn(ShooterSubclass.targetRPM);
                if (shooter.isAtVelocity(ShooterSubclass.targetRPM) && !hasRumbled) {
                    gamepad1.rumble(500);
                    hasRumbled = true;
                }

            } else {
                shooter.shooterOff();
                hasRumbled = false;
            }

            if (gamepad1.right_bumper && !lastRB) {
                holdServoToggled = !holdServoToggled;
            }

            if (holdServoToggled) {
                servo.servoShoot();
            } else {
                servo.servoBlock();
            }

            if (gamepad1.y && !lastYButtonPressed) {
                rampServoToggled = !rampServoToggled;
                if (rampServoToggled) {
                    servo.servoUp();
                } else {
                    servo.servoDown();
                }
            }

            if (gamepad1.right_stick_y < -0.15 && gamepad1.share) {
                servo.rampServoIncrementUp();
            } else if (gamepad1.right_stick_y > 0.15 && gamepad1.share) {
                servo.rampServoIncrementDown();
            }
        }

        lastRB = gamepad1.right_bumper;
        lastYButtonPressed = gamepad1.y;

        shooter.update();

        if (gamepad2.start) {
            if (gamepad2.dpad_up && !lastDpadUp) ShooterSubclass.adjustTargetRPM(5);
            if (gamepad2.dpad_down && !lastDpadDown) ShooterSubclass.adjustTargetRPM(-5);
        }
        lastDpadUp = gamepad2.dpad_up;
        lastDpadDown = gamepad2.dpad_down;

        if (gamepad2.a && !lastA) ShooterSubclass.setTargetRPM(3300);
        if (gamepad2.b && !lastB) ShooterSubclass.setTargetRPM(3500);

        lastA = gamepad2.a;
        lastB = gamepad2.b;

        Scheduler.execute();

        telemetry.addData("Sequence Active", isShootingSequenceRunning);
        telemetry.addData("Target RPM", ShooterSubclass.targetRPM);
        telemetry.addData("Actual RPM", shooter.getRPM());
        telemetry.addData("RPM Error", ShooterSubclass.targetRPM - shooter.getRPM());
        telemetry.addData("Servo Pos", servo.getHoldPosition());
        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());
        telemetry.update();
    }

    private void driveToSavedPose(Pose targetPose) {
        Pose currentPose = follower.pose();
        double distError = Math.hypot(targetPose.x() - currentPose.x(), targetPose.y() - currentPose.y());
        double headingError = Math.abs(Math.atan2(Math.sin(targetPose.heading() - currentPose.heading()), Math.cos(targetPose.heading() - currentPose.heading())));

        if (distError > 0.5 || headingError > Math.toRadians(2.0)) {
            try {
                PathResult result = Weaver.builder()
                        .start(PedroPathingConverter.toPoint(currentPose))
                        .obstacles(hiveAudience, hiveRear)
                        .addTarget(PedroPathingConverter.toPoint(targetPose), HeadingPolicy.LOCKED)
                        .build();
                follower.follow(PedroPathingConverter.toPath(result));
                weaverDriving = true;
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void stop() {
        Scheduler.reset();
    }
}