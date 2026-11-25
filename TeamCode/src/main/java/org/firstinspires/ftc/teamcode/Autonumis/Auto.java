package org.firstinspires.ftc.teamcode.Autonumis;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.subassemblies.Intake;
import org.firstinspires.ftc.teamcode.subassemblies.Launcher;
import org.firstinspires.ftc.teamcode.subassemblies.flowerServo;
import org.firstinspires.ftc.teamcode.subassemblies.servoGate;

@Autonomous(name = "Auto", group = "Autonomous")
public class Auto extends LinearOpMode {
    boolean red = false;
    boolean blue = false;
    boolean left = false;
    boolean right = false;
    boolean colorSelected = false;
    boolean locationSelected = false;
    boolean confirmed = false;
    boolean telemetryFix = false;

    Launcher launch = new Launcher();
    flowerServo Flow = new flowerServo();
    Intake intake = new Intake();
    servoGate servoGate = new servoGate();

    private final PoseFactory poseFactory = PoseFactory.degrees();

    public final Pose startBlueRight = poseFactory.of(83.5188, 133.5213, -90);
    private final Pose launchFlower = poseFactory.of(135.5383, 94.766, 0);
    private final Pose flowerLaunchStart = poseFactory.of(135.5383, 94.766, 0);
    private final Pose flowerLaunch = poseFactory.of(84.6532, 22.3029, 90);
    private final Pose flowerLaunchControl1 = poseFactory.of(138.4403, 30.3363, 0);
    private final Pose launchFlower2Start = poseFactory.of(84.6532, 22.3029, -90);
    private final Pose launchFlower2 = poseFactory.of(94.5991, 3.5844, -90);
    private final Pose flowerLaunch2Start = poseFactory.of(94.5991, 3.5844, 0);
    private final Pose flowerLaunch2 = poseFactory.of(80.0097, 22.2789, 90);
    private final Pose launchParkStart = poseFactory.of(82.6558, 28.512, 0);
    private final Pose launchPark = poseFactory.of(136.4274, 31.2004, 0);

    Path launchToFlowerABFar() {
        return Paths.line(startBlueRight, launchFlower).linear(startBlueRight, launchFlower);
    }

    public Path flowerToLaunch() {
        return Paths.curve(flowerLaunchStart, flowerLaunchControl1, flowerLaunch).linear(flowerLaunchStart, flowerLaunch);
    }

    public Path launchToFlower2() {
        return Paths.line(launchFlower2Start, launchFlower2).linear(launchFlower2Start, launchFlower2);
    }

    public Path flowerToLaunch2() {
        return Paths.line(flowerLaunch2Start, flowerLaunch2).linear(flowerLaunch2Start, flowerLaunch2);
    }

    public Path launchToPark() {
        return Paths.line(launchParkStart, launchPark).linear(launchParkStart, launchPark);
    }

    public Follower follower;

    public Command BlueRight() {
        return sequential(
                instant(() -> servoGate.Active()),
                instant(() -> launch.PHiveLaunch()),
                instant(() -> servoGate.Hold()),
                parallel(
                        follow(follower, launchToFlowerABFar()),
                        waitMs(1000),
                        instant(() -> Flow.setDown()),
                        instant(() -> intake.fullPower()),
                        waitMs(3000)),
                parallel(
                        instant(() -> intake.stop()),
                        follow(follower, flowerToLaunch())),
                parallel(
                        instant(() -> servoGate.Active()),
                        instant(() -> intake.fullPower()),
                        instant(() -> Flow.setUp())),
                instant(() -> launch.PHiveLaunch()),
                instant(() -> intake.stop()),
                parallel(
                        follow(follower, launchToFlower2()),
                        waitMs(2000),
                        instant(() -> Flow.setDown()),
                        instant(() -> intake.fullPower())),
                waitMs(3000),
                follow(follower, flowerToLaunch2()),
                parallel(
                        instant(() -> servoGate.Active()),
                        instant(() -> Flow.setUp()),
                        instant(() -> intake.fullPower())
                ),
                instant(() -> launch.PHiveLaunch()),
                parallel(
                        instant(() -> intake.stop())),

                follow(follower, launchToPark())
        );
    }


    @Override
    public void runOpMode() throws InterruptedException {
        // declare subassembly classes
        // subassembly class

        // name subassembly classes
        // name

        autoBlueRight ABFar = new autoBlueRight();
        while (!confirmed) {


            while (!colorSelected) {
                telemetry.addLine("press X for blue, press B for red");
                telemetry.update();
                if (gamepad1.bWasReleased()) {
                    red = true;
                    colorSelected = true;
                } else {
                    if (gamepad1.xWasReleased()) {
                        blue = true;
                        colorSelected = true;
                    }
                }

            }


            while (!locationSelected) {
                telemetry.addLine("press Up for Right, press Down for Left");
                telemetry.update();
                if (gamepad1.dpadDownWasReleased()) {
                    left = true;
                    locationSelected = true;
                } else {
                    if (gamepad1.dpadUpWasReleased()) {
                        right = true;
                        locationSelected = true;
                    }
                }
            }

            if (blue && left) {
                telemetry.addLine("blue left selected :]");
            } else if (blue && right) {
                telemetry.addLine("blue right selected :]");
                Scheduler.reset();
                schedule(BlueRight());
            } else if (red && left) {
                telemetry.addLine("red left without saying goodbye :(");
            } else if (red && right) {
                telemetry.addLine("red isnt right because blue is a better color but ok i guess :/");
            }
            telemetry.addLine("Press A to confirm, B to reset");
            telemetry.update();
            if (gamepad1.bWasReleased()) {
                locationSelected = false;
                colorSelected = false;
                confirmed = false;
            } else if (gamepad1.aWasReleased()) {
                locationSelected = true;
                colorSelected = true;
                confirmed = true;
            }
        }


        waitForStart();
//        Follower follower = ABFar.follower;


        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

        }
    }
}

