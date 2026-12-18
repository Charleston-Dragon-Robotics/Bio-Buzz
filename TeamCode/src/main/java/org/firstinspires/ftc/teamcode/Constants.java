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
        c.xPodOffset.set(2.3361054367906466);
        c.yPodOffset.set(-1.1439342198409432);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.353640995119253);
                Controller secondaryTranslationalForward = Controller.proportional(0.13066089823514118);
                Controller primaryTranslationalLateral = Controller.proportional(0.4308561706013185);
                Controller secondaryTranslationalLateral = Controller.proportional(0.1591898423482765);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.018501945533444877));
                c.brake.set(Controller.proportionalFeedforward(0.015726653703428146));

                c.headingFeedback.set(Controller.proportional(4.588073983861432));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06291883968960814, 0.003156143583858248));

                c.linearBrakeCoefficients.set(Matrix.diag(0.08927862840897456, 0.06746472314344505));
                c.quadraticBrakeCoefficients.set(Matrix.diag(6.275041820033187E-4, 0.00118100799861565));

                c.maxAchievableForwardVelocity.set(57.92998215179637);
                c.maxAchievableStrafeVelocity.set(47.17620753902924);
                c.naturalForwardDeceleration.set(59.30710698877845);
                c.naturalStrafeDeceleration.set(73.78157171077846);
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