package org.firstinspires.ftc.teamcode.pedro.examples.frog.subclasses;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

@Config
public class ServoSubclass {

    private Servo holdServo, rampServo,rampServo2;
    public static double holdServoPos = 0.25;
    public static double rampServoPos = 0.0;


    public void init(HardwareMap hardwareMap) {
        holdServo = hardwareMap.get(Servo.class,"holdServo");
        rampServo = hardwareMap.get(Servo.class, "rampServo");
        rampServo2 = hardwareMap.get(Servo.class, "rampServo2");
        rampServo.setDirection(Servo.Direction.FORWARD);
        rampServo2.setDirection(Servo.Direction.REVERSE);
        holdServo.setPosition(holdServoPos);
        rampServo.setPosition(rampServoPos);
        rampServo2.setPosition(rampServoPos);
    }

    public void update() {
        holdServoPos = Math.max(0.0, Math.min(1.0, holdServoPos));
        holdServo.setPosition(holdServoPos);
    }

    public void servoBlock() {
        holdServoPos = 0.30; //0.75
        holdServo.setPosition(holdServoPos);
    }

    public void servoShoot() {
        holdServoPos = 0.53; //0.5
        holdServo.setPosition(holdServoPos);
    }

    public void servoUp() {
        rampServoPos = 0.8;
        rampServo.setPosition(rampServoPos);
        rampServo2.setPosition(rampServoPos);
    }

    public void servoDown() {
        rampServoPos = 0.0;
        rampServo.setPosition(rampServoPos);
        rampServo2.setPosition(rampServoPos);
    }

    public void holdServoIncrementUp() {
        holdServoPos = Math.min(1.0, holdServoPos + 0.01);

        holdServo.setPosition(holdServoPos);
    }

    public void holdServoIncrementDown() {
        holdServoPos = Math.max(0.0, holdServoPos - 0.01);

        holdServo.setPosition(holdServoPos);
    }

    public void rampServoIncrementUp() {
        rampServoPos = Math.min(1.0, rampServoPos + 0.01);

        rampServo.setPosition(rampServoPos);
        rampServo2.setPosition(rampServoPos);
    }

    public void rampServoIncrementDown() {
        rampServoPos = Math.max(0.0, rampServoPos - 0.01);

        rampServo.setPosition(rampServoPos);
        rampServo2.setPosition(rampServoPos);
    }
//    public void incrementServo(double increment) {
//        if (increment > 0) {
//            rampServoPos = Math.min(1.0, rampServoPos + increment);
//            rampServo.setPosition(rampServoPos);
//            rampServo2.setPosition(rampServoPos);
//        }
//        else if (increment < 0) {
//            rampServoPos = Math.max(0.0, rampServoPos + increment);
//            rampServo.setPosition(rampServoPos);
//            rampServo2.setPosition(rampServoPos);
//        }
//    }

    public double getHoldPosition() {
        return holdServo.getPosition();
    }
    public double getRampServoPos() {
        return rampServo.getPosition();
    }
}
