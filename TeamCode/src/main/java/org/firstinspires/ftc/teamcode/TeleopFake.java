package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subassemblies.driveTrain;

@TeleOp(name = "Fake", group = "Teleop")
// this is the thing that we run
public class TeleopFake extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {

        driveTrain Train = new driveTrain();

        Train.init(this, false);

        GamepadStates newGamePad1 = new GamepadStates(gamepad1);
        GamepadStates newGamePad2 = new GamepadStates(gamepad2);

        waitForStart();

        while (opModeIsActive()) {


//            Gate.servoGate.setPosition(.3);

            newGamePad1.updateState();
            newGamePad2.updateState();


            if (newGamePad1.left_trigger.state) {
                Train.multi(-gamepad1.left_stick_y / 2, gamepad1.left_stick_x / 2, gamepad1.right_stick_x / 2, false);
            } else {
                Train.multi(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x, false);
            }

        }
    }
}
