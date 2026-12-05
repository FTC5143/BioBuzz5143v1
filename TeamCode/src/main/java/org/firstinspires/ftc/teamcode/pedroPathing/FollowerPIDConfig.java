package org.firstinspires.ftc.teamcode.pedroPathing;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;

@Configurable
public class FollowerPIDConfig {

    // Primary & Secondary Translational Gains
    public static volatile double primaryForwardP = 0.2610484376206172;
    public static volatile double secondaryForwardP = 0.0964504223580981;
    public static volatile double primaryLateralP = 0.31982413494612294;
    public static volatile double secondaryLateralP = 0.11816647200431536;

    // Feedforward Gains
    public static volatile double coastF = 0.013524391273037647;
    public static volatile double brakeF = 0.011495732582081999;

    // Heading Feedback & Braking
    public static volatile double headingP = 5.0;
    public static volatile double headingBrakeLinear = 0.06944465549537716;
    public static volatile double headingBrakeQuadratic = 0.002261174223295327;

    // Linear & Quadratic Brake Matrices
    public static volatile double linearBrakeForward = 0.13306223305360412;
    public static volatile double linearBrakeLateral = 0.07234494402127903;
    public static volatile double quadraticBrakeForward = -5.405862243939533E-4;
    public static volatile double quadraticBrakeLateral = 9.618181055288052E-4;

    // Velocities & Decelerations
    public static volatile double maxForwardVelocity = 74.34293959089521;
    public static volatile double maxStrafeVelocity = 60.70535207374944;
    public static volatile double forwardDeceleration = 31.410933147205544;
    public static volatile double strafeDeceleration = 60.54827610336701;

    // Cache to prevent recreating Foresight algorithm on every frame unless changed
    private static double appliedPrimaryForwardP = Double.NaN;
    private static double appliedSecondaryForwardP = Double.NaN;
    private static double appliedPrimaryLateralP = Double.NaN;
    private static double appliedSecondaryLateralP = Double.NaN;
    private static double appliedCoastF = Double.NaN;
    private static double appliedBrakeF = Double.NaN;
    private static double appliedHeadingP = Double.NaN;
    private static double appliedHeadingBrakeLinear = Double.NaN;
    private static double appliedHeadingBrakeQuadratic = Double.NaN;
    private static double appliedLinearBrakeForward = Double.NaN;
    private static double appliedLinearBrakeLateral = Double.NaN;
    private static double appliedQuadraticBrakeForward = Double.NaN;
    private static double appliedQuadraticBrakeLateral = Double.NaN;
    private static double appliedMaxForwardVelocity = Double.NaN;
    private static double appliedMaxStrafeVelocity = Double.NaN;
    private static double appliedForwardDeceleration = Double.NaN;
    private static double appliedStrafeDeceleration = Double.NaN;

    public static ForesightConfig createConfig() {
        return new ForesightConfig(c -> {
            Controller primaryForward = Controller.proportional(primaryForwardP);
            Controller secondaryForward = Controller.proportional(secondaryForwardP);
            Controller primaryLateral = Controller.proportional(primaryLateralP);
            Controller secondaryLateral = Controller.proportional(secondaryLateralP);

            c.forwardTranslational.set(Controller.piecewise(secondaryForward).put(2.5, primaryForward));
            c.strafeTranslational.set(Controller.piecewise(secondaryLateral).put(2.5, primaryLateral));

            c.coast.set(Controller.proportionalFeedforward(coastF));
            c.brake.set(Controller.proportionalFeedforward(brakeF));

            c.headingFeedback.set(Controller.proportional(headingP));
            c.headingBrakeCoefficients.set(Vector2D.cartesian(headingBrakeLinear, headingBrakeQuadratic));

            c.linearBrakeCoefficients.set(Matrix.diag(linearBrakeForward, linearBrakeLateral));
            c.quadraticBrakeCoefficients.set(Matrix.diag(quadraticBrakeForward, quadraticBrakeLateral));

            c.maxAchievableForwardVelocity.set(maxForwardVelocity);
            c.maxAchievableStrafeVelocity.set(maxStrafeVelocity);
            c.naturalForwardDeceleration.set(forwardDeceleration);
            c.naturalStrafeDeceleration.set(strafeDeceleration);
        });
    }

    /**
     * Checks if any PID or foresight config parameter changed in Panels.
     * If changed, applies the updated Foresight algorithm to the follower live.
     */
    public static void updateFollowerPID(Follower follower) {
        if (follower == null) return;

        if (primaryForwardP != appliedPrimaryForwardP ||
            secondaryForwardP != appliedSecondaryForwardP ||
            primaryLateralP != appliedPrimaryLateralP ||
            secondaryLateralP != appliedSecondaryLateralP ||
            coastF != appliedCoastF ||
            brakeF != appliedBrakeF ||
            headingP != appliedHeadingP ||
            headingBrakeLinear != appliedHeadingBrakeLinear ||
            headingBrakeQuadratic != appliedHeadingBrakeQuadratic ||
            linearBrakeForward != appliedLinearBrakeForward ||
            linearBrakeLateral != appliedLinearBrakeLateral ||
            quadraticBrakeForward != appliedQuadraticBrakeForward ||
            quadraticBrakeLateral != appliedQuadraticBrakeLateral ||
            maxForwardVelocity != appliedMaxForwardVelocity ||
            maxStrafeVelocity != appliedMaxStrafeVelocity ||
            forwardDeceleration != appliedForwardDeceleration ||
            strafeDeceleration != appliedStrafeDeceleration) {

            appliedPrimaryForwardP = primaryForwardP;
            appliedSecondaryForwardP = secondaryForwardP;
            appliedPrimaryLateralP = primaryLateralP;
            appliedSecondaryLateralP = secondaryLateralP;
            appliedCoastF = coastF;
            appliedBrakeF = brakeF;
            appliedHeadingP = headingP;
            appliedHeadingBrakeLinear = headingBrakeLinear;
            appliedHeadingBrakeQuadratic = headingBrakeQuadratic;
            appliedLinearBrakeForward = linearBrakeForward;
            appliedLinearBrakeLateral = linearBrakeLateral;
            appliedQuadraticBrakeForward = quadraticBrakeForward;
            appliedQuadraticBrakeLateral = quadraticBrakeLateral;
            appliedMaxForwardVelocity = maxForwardVelocity;
            appliedMaxStrafeVelocity = maxStrafeVelocity;
            appliedForwardDeceleration = forwardDeceleration;
            appliedStrafeDeceleration = strafeDeceleration;

            follower.setAlgorithm(new Foresight(createConfig()));
        }
    }
}
