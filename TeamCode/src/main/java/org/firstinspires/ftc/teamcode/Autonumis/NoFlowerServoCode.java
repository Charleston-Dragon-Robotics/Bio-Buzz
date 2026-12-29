package org.firstinspires.ftc.teamcode.Autonumis;


import com.pedropathing.api.Paths;


import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.follower.Follower;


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
    servoGate servoGate = new servoGate();
    Intake intake = new Intake();
    Launcher launch = new Launcher();



    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(79.9764, 134.2285, -90);
    private final Pose launchToGarden = poseFactory.of(113.3861, 136.0326, 0);
    private final Pose gardenIntakeStart = poseFactory.of(113.3861, 136.0326, 0);
    private final Pose gardenIntake = poseFactory.of(135.8007, 136.521, 0);
    private final Pose gardenToLaunchStart = poseFactory.of(135.8007, 136.521, 0);
    private final Pose gardenToLaunch = poseFactory.of(84.3232, 30.0291, 90);
    private final Pose gardenToLaunchControl1 = poseFactory.of(116.6069, 24.2862, 0);
    private final Pose launchToPlayerStart = poseFactory.of(84.3232, 30.0291, 90);
    private final Pose launchToPlayer = poseFactory.of(137.3576, 55.5696, 0);
    private final Pose playerToLaunchStart = poseFactory.of(137.3576, 55.5696, 0);
    private final Pose playerToLaunch = poseFactory.of(83.574, 25.5187, 90);
    private final Pose point6Start = poseFactory.of(83.574, 25.5187, 90);
    private final Pose point6 = poseFactory.of(132.9833, 34.8006, 0);

    public Path launchToGardenPath() {
        return Paths.line(start, launchToGarden).linear(start, launchToGarden);
    }

    public Path gardenIntakePath() {
        return Paths.line(gardenIntakeStart, gardenIntake).linear(gardenIntakeStart, gardenIntake);
    }

    public Path gardenToLaunchPath() {
        return Paths.curve(gardenToLaunchStart, gardenToLaunchControl1, gardenToLaunch).linear(gardenToLaunchStart, gardenToLaunch);
    }

    public Path launchToPlayerPath() {
        return Paths.line(launchToPlayerStart, launchToPlayer).linear(launchToPlayerStart, launchToPlayer);
    }

    public Path playerToLaunchPath() {
        return Paths.line(playerToLaunchStart, playerToLaunch).linear(playerToLaunchStart, playerToLaunch);
    }

    public Path LaunchToParkPath() {
        return Paths.line(point6Start, point6).linear(point6Start, point6);
    }
    private Command shoot() {
        return sequential(
                instant(() -> servoGate.Active()),
                instant(() -> intake.control(0.5)),
                instant(() -> launch.PHiveLaunch()),
                waitMs(3000),
                instant(() -> launch.stop())
        );
    }





    // Autonomous routine
    // Parallel statements make everything inside happens at once.
    public Command autoRoutine() {
        return sequential(
                //Opens servoGate, powers intake, and launches from first position.
//                shoot(),
                //After launch stop, sets close servoGate to hold pollen, heads to the garden for pollen, then stops intake.
                follow(follower, launchToGardenPath()),
                instant(() -> intake.fullPower()),
                follow(follower, gardenIntakePath()),

                instant(() -> intake.stop()),
//                // Heads to launch, opens gate, pushes pollen to the launcher, and launches.
                follow(follower, gardenToLaunchPath()),
//                shoot()
//                // Closes servo gate, moves to where player would set pollen, stops the intake after a second and a half, and heads to launch.
                parallel(
                        instant(() -> servoGate.Hold()),
                        follow(follower, launchToPlayerPath()),
                        instant(() -> intake.fullPower())),
                waitMs(1500),
                parallel(
                        instant(() -> intake.stop()),
                        follow(follower, playerToLaunchPath())),
//                follow(follower, LaunchToPark()),
//                // Launches, opens servo gate, and pushes the pollen into launcher using intake.
//                shoot(),
//                //Stops launcher, and intake.
                instant(() -> launch.stop()),
                instant(() -> intake.stop())
        );
    }

    public static Follower follower;
    @Override
    public void runOpMode() throws InterruptedException{

        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();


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






