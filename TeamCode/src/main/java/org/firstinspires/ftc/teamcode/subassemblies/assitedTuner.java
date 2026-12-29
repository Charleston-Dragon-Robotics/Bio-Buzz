package org.firstinspires.ftc.teamcode.subassemblies;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.GamepadStates;


@TeleOp(name = "assistedTuner", group = "Teleop")
public class assitedTuner extends LinearOpMode {


    private static ElapsedTime stopwatch = new ElapsedTime();

    @Override
    public void runOpMode() throws InterruptedException {

        String currentLaunchMode = "Hive";

        //    driveTrain Drive = new driveTrain();
        Launcher Launch = new Launcher();
        servoGate Gate = new servoGate();
        Intake Intake = new Intake();


        boolean Debug               = true;

        int     VarIDX              = 0;

        double  maxVelocity         = Double.parseDouble(null);;
        int     targetVelocity      = 1500;

        double  idealKf             = Double.parseDouble(null);;
        double  idealKp             = Double.parseDouble(null);;
        double  maxError            = Double.parseDouble(null);;

        double  kf                  = Double.parseDouble(null);;
        double  kp                  = Double.parseDouble(null);;
        double  ki                  = Double.parseDouble(null);;
        double  kd                  = Double.parseDouble(null);;

        GamepadStates newGamePad1 = new GamepadStates(gamepad1);
        GamepadStates newGamePad2 = new GamepadStates(gamepad2);
        newGamePad1.updateState();

        if (Debug) {
            telemetry.addLine("flyWheelTest init start");
        }

//        Drive.init(this);
        Launch.init(this, Debug);
        Gate.init(this);
        Intake.init(this);

        if (Debug) {
            telemetry.addLine("flyWheelTest init complete");
        }

        waitForStart();
        while (opModeIsActive()) {

            Gate.Active();

            Intake.fullPower();
//            telemetry.update();

            if (newGamePad1.start.released && Debug) {
                Debug = false;
                telemetry.update();
            } else if (newGamePad1.start.released && !Debug) {
                Debug = true;
                telemetry.update();
            }

            switch (VarIDX) {
                case 0:

                    maxVelocity = Launch.velocityTest(Debug);
                    telemetry.addData("Max reading: ", maxVelocity);
                    telemetry.update();

                    telemetry.addLine("finished case zero while loop");
                    Launch.stop();
                    kf = 32767 / maxVelocity;
                    VarIDX = 1;
                    break;
                case 1:
                    telemetry.addLine("Started case 1");
                    telemetry.update();
                    idealKf = Launch.kfTest(1800, kf, Debug);
                    telemetry.addData("Ideal KF: ", idealKf);
                    telemetry.update();
                    VarIDX = 2;
                    break;
                case 2:
                    Launch.velocity(0, idealKf, targetVelocity, Debug);
                    if (newGamePad1.dpad_left.released && targetVelocity >= 100) {
                        targetVelocity -= 100;
                    } else if (newGamePad1.dpad_right.released && targetVelocity <= (maxVelocity - 100)) {
                        targetVelocity += 100;
                    }
                    if (newGamePad1.left_bumper.released && targetVelocity >= 50) {
                        targetVelocity -= 50;
                    } else if (newGamePad1.right_bumper.released && targetVelocity <= (maxVelocity - 50)) {
                        targetVelocity += 50;
                    }
                    if (newGamePad1.x.released && targetVelocity >= 25) {
                        targetVelocity -= 25;
                    } else if (newGamePad1.b.released && targetVelocity <= (maxVelocity - 25)) {
                        targetVelocity += 25;
                    }
                    if (newGamePad1.a.released && targetVelocity >= 10) {
                        targetVelocity -= 10;
                    } else if (newGamePad1.y.released && targetVelocity <= (maxVelocity - 10)) {
                        targetVelocity += 10;
                    }

                    double error = targetVelocity - Launch.getV();
                    telemetry.addData("TargetVelocity: ", targetVelocity);
                    telemetry.addData("Error: ", error);
                    telemetry.update();
                    newGamePad1.updateState();
                    if (newGamePad1.start.released) {
                        VarIDX = 3;
                    }
                    break;
                case 3:
                    maxError = Launch.errorTuner(idealKf, targetVelocity, Debug);
                    VarIDX = 4;
                case 4:
                    idealKp = Launch.kpTest(idealKf, targetVelocity, maxError, Debug);
                    VarIDX = 5;
                    break;
                case 5:
                    Launch.velocity(idealKp, idealKf, targetVelocity, Debug);
                    if (newGamePad1.a.released){
                        VarIDX = 6;
                    }
                    break;
                case 6:
                    telemetry.addData("ideal Kp", idealKp);
                    telemetry.addData("ideal Kf", idealKf);
                    telemetry.addData("max velocity", maxVelocity);
                    telemetry.addData("target velocity", targetVelocity);


            }

        }
    }
}