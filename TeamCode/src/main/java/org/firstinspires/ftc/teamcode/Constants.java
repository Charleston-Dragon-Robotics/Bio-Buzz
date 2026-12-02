package org.firstinspires.ftc.teamcode;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.procedures.Tests;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("FrontLM");
        c.frontRightName.set("FrontRM");
        c.backLeftName.set("BackLM");
        c.backRightName.set("BackRM");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("odo");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(0.3680215294905535);
        c.yPodOffset.set(-1.2105853914275884);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.825408453325985);
                Controller secondaryTranslationalForward = Controller.proportional(0.3049663681838799);
                Controller primaryTranslationalLateral = Controller.proportional(3.432180420821539);
                Controller secondaryTranslationalLateral = Controller.proportional(1.2680989559436755);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.026306514403400764));
                c.brake.set(Controller.proportionalFeedforward(0.02236053724289065));

                c.headingFeedback.set(Controller.proportional(89.07799402416244));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.0653318458566777, 0.005720038706282776));

                c.linearBrakeCoefficients.set(Matrix.diag(1.0961774916911053, 0.056543215995601206));
                c.quadraticBrakeCoefficients.set(Matrix.diag(-0.026191199087033226, 0.0033565490498099347));

                c.maxAchievableForwardVelocity.set(48.38920266069472);
                c.maxAchievableStrafeVelocity.set(33.38537431312252);
                c.naturalForwardDeceleration.set(53.31533525006689);
                c.naturalStrafeDeceleration.set(73.35953298959316);
            }
    );



    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}