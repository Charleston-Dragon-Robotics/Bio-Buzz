package org.firstinspires.ftc.teamcode.subassemblies;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.GamepadStates;

@TeleOp(name = "turnTableTuner", group = "TeleOp")
public class turnTableTuner extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException{

        Launcher Launch = new Launcher();

        int limitFinderIDX = 0;

        double TTLeftLimit = Double.parseDouble(null);
        double TTRightLimit = Double.parseDouble(null);

        boolean TTCenterConfermed  = false;
        boolean TTLeftLimitConfermed  = false;
        boolean TTRightLimitConfermed  = false;


        GamepadStates newGamePad1 = new GamepadStates(gamepad1);
        GamepadStates newGamePad2 = new GamepadStates(gamepad2);

        waitForStart();
        while (opModeIsActive()){
            telemetry.addData("turnTableMotor pos:", Launch.turnTableFindPostion() );
            telemetry.addData("turnTableMotor left limit",TTLeftLimit);
            telemetry.addData("turnTableMotor right limit", TTRightLimit);
            switch (limitFinderIDX) {
                case 0:
                    telemetry.addLine("move to the left turn limit");
                    telemetry.addLine("Press A once center is reached");
                    telemetry.update();
                    if (newGamePad2.a.released) {
                        limitFinderIDX =1;
                    }
                case 1:
                    telemetry.addLine("move to the left turn limit");
                    telemetry.addLine("Press A once Limit is reached");
                    telemetry.update();
                    if (newGamePad2.a.released) {
                        TTLeftLimit = Launch.turnTableFindPostion();
                        limitFinderIDX =2;
                    }
                case 2:
                    telemetry.addLine("move to the right turn limit");
                    telemetry.addLine("Press A once limit is reached");
                    telemetry.update();
                    if (newGamePad2.a.released) {
                        TTRightLimit = Launch.turnTableFindPostion();
                        limitFinderIDX =3;
                    }
                case 3:
                    telemetry.addData("turnTableMotor left limit",TTLeftLimit);
                    telemetry.addData("turnTableMotor right limit", TTRightLimit);
                    telemetry.update();
            }

        }
    }
}
