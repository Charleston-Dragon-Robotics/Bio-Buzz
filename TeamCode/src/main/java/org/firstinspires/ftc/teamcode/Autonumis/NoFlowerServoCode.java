package org.firstinspires.ftc.teamcode.Autonumis;


import static com.pedropathing.api.Paths.*;

import com.pedropathing.api.Paths;


import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.subassemblies.servoGate;
import org.firstinspires.ftc.teamcode.subassemblies.*;


@Autonomous(name = "NoFlowerServo", group = "Autonomous")
public class NoFlowerServoCode extends LinearOpMode {


    private Follower follower;
    servoGate servoGate = new servoGate();
    Launcher launch = new Launcher();
    Intake intake = new Intake();


    private final PoseFactory poseFactory = PoseFactory.degrees();


    private final Pose start = poseFactory.of(82.7278, 131.8125, 90);
    private final Pose launchtoGarden = poseFactory.of(130.091, 137.2118, 180);
    private final Pose gardentoLaunch = poseFactory.of(85.0018, 30.5348, -4.7745);
    private final Pose gardentoLaunchControl1 = poseFactory.of(124.3814, 27.2456, 0);
    private final Pose launchtoPlayer = poseFactory.of(134.746, 12.1718, 171.987);
    private final Pose launchtoPlayerControl1 = poseFactory.of(103.2871, 16.6003, 0);
    private final Pose playertoLaunch = poseFactory.of(85.1464, 29.4659, -19.2224);

    public Path launchtoGarden() {
        return Paths.line(start, launchtoGarden).linear(start, launchtoGarden);
    }


    public Path gardentoLaunch() {
        return Paths.curve(launchtoGarden, gardentoLaunchControl1, gardentoLaunch).reverseTangent();
    }


    public Path launchtoPlayer() {
        return Paths.curve(gardentoLaunch, launchtoPlayerControl1, launchtoPlayer).reverseTangent();
    }


    public Path playertoLaunch() {
        return Paths.line(launchtoPlayer, playertoLaunch).reverseTangent();
    }


    // Autonomous routine
    // Parallel statements make everything inside happens at once.
    public Command autoRoutine() {
        return sequential(
                //Opens servoGate, powers intake, and launches from first position.
                parallel(
                        instant(() -> servoGate.Active()),
                        instant(() -> intake.fullPower()),
                        instant(() -> launch.PHiveLaunch()),
                        waitMs(1500)),
                instant(() -> launch.stop()),
                //After launch stop, sets close servoGate to hold pollen, heads to the garden for pollen, then stops intake.
                parallel(
                        instant(() -> servoGate.Hold()),
                        follow(follower, launchtoGarden()),
                        waitMs(1500),
                        instant(() -> intake.stop())),
                // Heads to launch, opens gate, pushes pollen to the launcher, and launches.
                parallel(
                        follow(follower, gardentoLaunch()),
                        instant(() -> servoGate.Active()),
                        instant(() -> intake.fullPower())),
                        instant(() -> launch.PHiveLaunch()),
                        waitMs(1500),
                // Closes servo gate, moves to where player would set pollen, stops the intake after a second and a half, and heads to launch.
                parallel(
                        instant(() -> servoGate.Hold()),
                        follow(follower, launchtoPlayer()),
                        waitMs(3000),
                        instant(() -> intake.stop()),
                        follow(follower, playertoLaunch())),
                // Launches, opens servo gate, and pushes the pollen into launcher using intake.
                parallel(
                        instant(() -> launch.PHiveLaunch()),
                        instant(() -> servoGate.Active()),
                        instant(() -> intake.fullPower())),
                        waitMs(1500),
                //Stops launcher, and intake.
                instant(() -> launch.stop()),
                instant(() -> intake.stop()));
    }


    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();


        waitForStart();
        schedule(autoRoutine());


        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();
            servoGate.init(this);
            intake.init(this);
            launch.init(this, true);


            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());


            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }


            telemetry.update();
        }
    }
}






