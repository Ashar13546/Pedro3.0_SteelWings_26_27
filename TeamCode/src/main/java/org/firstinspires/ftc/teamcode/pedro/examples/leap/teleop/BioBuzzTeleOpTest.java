package org.firstinspires.ftc.teamcode.pedro.examples.leap.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.pedro.examples.leap.subclasses.ServoSubclass;
import org.firstinspires.ftc.teamcode.pedro.examples.leap.subclasses.ShooterSubclass;
import org.firstinspires.ftc.teamcode.pedro.examples.leap.subclasses.TransferSubclass;

@TeleOp
public class BioBuzzTeleOpTest extends LinearOpMode {
    private TransferSubclass transfer;
    private boolean holdServoToggled = false;
    private boolean lastRB = false;
    private boolean rampServoToggled = false;
    private boolean lastYButtonPressed = false;

    private boolean lastDpadUp = false;
    private boolean lastDpadDown = false;
    private boolean lastA = false;
    private boolean lastB = false;

    private Pose savedPose = null;
    private Pose savedPose2 = null;
    private boolean weaverDriving = false;
    private boolean hasRumbled = false;

    private boolean lastUp = false;
    private boolean lastDown = false;
    private boolean lastDpadLeft = false;
    private boolean lastDpadRight = false;
    @Override
    public void runOpMode() throws InterruptedException {
        transfer = new TransferSubclass();

        transfer.init(hardwareMap);
        // Declare our motors
        // Make sure your ID's match your configuration
        DcMotor transfer1 = hardwareMap.dcMotor.get("transfer1");
        DcMotor frontLeftMotor = hardwareMap.dcMotor.get("frontLeftMotor");
        DcMotor backLeftMotor = hardwareMap.dcMotor.get("backLeftMotor");
        DcMotor frontRightMotor = hardwareMap.dcMotor.get("frontRightMotor");
        DcMotor backRightMotor = hardwareMap.dcMotor.get("backRightMotor");

        // Reverse the right side motors. This may be wrong for your setup.
        // If your robot moves backwards when commanded to go forwards,
        // reverse the left side instead.
        // See the note about this earlier on this page.
//        frontRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
//        backRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {

            if (gamepad1.left_trigger > 0.05) {
                transfer1.setPower(gamepad1.left_trigger);
            } else if (gamepad1.left_bumper) {
                transfer1.setPower(-0.8);
            } else {
                transfer1.setPower(0.0);
            }

            double y = -gamepad1.left_stick_y; // Remember, Y stick value is reversed
            double x = gamepad1.left_stick_x * 1.1; // Counteract imperfect strafing
            double rx = gamepad1.right_stick_x;

            // Denominator is the largest motor power (absolute value) or 1
            // This ensures all the powers maintain the same ratio,
            // but only if at least one is out of the range [-1, 1]
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            frontLeftMotor.setPower(frontLeftPower);
            backLeftMotor.setPower(backLeftPower);
            frontRightMotor.setPower(frontRightPower);
            backRightMotor.setPower(backRightPower);
        }
    }
}