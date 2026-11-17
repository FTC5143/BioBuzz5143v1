package org.firstinspires.ftc.teamcode.xcentrics.OpModes.TeleOp.Comp;


//import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.controllers.PIDController;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;


import org.firstinspires.ftc.teamcode.xcentrics.OpModes.TeleOp.LiveTeleopBase;
import org.firstinspires.ftc.teamcode.xcentrics.components.live.LauncherConfig;
import org.firstinspires.ftc.teamcode.xcentrics.robots.Robot;

@Configurable
@TeleOp(name = "TeleOp")
public class TeleopLive extends LiveTeleopBase {
    private enum PidGain {
        P, I, D, F
    }

    private DrivePowers drivePowers;
    private PidGain selectedPidGain = PidGain.P;
    private boolean pidTuningMode;
    private boolean previousTuningToggle;
    private boolean previousA;
    private boolean previousB;
    private boolean previousX;
    private boolean previousY;
    private boolean previousDpadUp;
    private boolean previousDpadDown;
    // Simulated robot position state
    private double robotX = -60.0;
    private double robotY = -60.0;
    private double robotHeadingRad = 0.0;

    private double lastTime = 0.0;
    private double progressT = 0.0;
    private final double pathDurationSec = 8.0;
    public static volatile double p = 0.25;
    @Override
    public void on_init() {
        robot.follower.setPose(robot.getRobotPose());
//        fieldManager.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());
//        fieldManager.setStyle("red","blue",2.0);
//        fieldManager.moveCursor(0.0,0.0);
//        fieldManager.img(10,10,fieldManager.registerImage( PanelsField.INSTANCE.getImages().getBIOBUZZ().getDARK()));
//        robot.follower.setPose(robot.getRobotPose());
    }

    @Override
    public void on_start() {
        lastTime = getRuntime();
    }

    @Override
    public void on_stop() {

    }

    @Override
    public void on_loop() {
//        // 1. Get the live coordinates from Pedro Pathing
//        // Replace the 0.0s below with your actual follower pose methods
//        double robotX = 0.0; // e.g., follower.poseUpdater.getPose().getX()
//        double robotY = 0.0; // e.g., follower.poseUpdater.getPose().getY()
//        double robotHeadingRad = 0.0; // e.g., follower.poseUpdater.getPose().getHeading()
//
//        // -------------------------------------------------------------
//        // 2. Draw Robot Body (Blue circle)
//        // -------------------------------------------------------------
//        fieldManager.setStyle(new Style("blue", "white", 2.0));
//        fieldManager.moveCursor(robotX, robotY);
//        fieldManager.circle(9.0); // 18-inch robot scaled (9-inch radius)
//
//        // -------------------------------------------------------------
//        // 3. Draw Robot Heading Direction (Red pointer line)
//        // -------------------------------------------------------------
//        double headingLength = 12.0;
//        double headingEndX = robotX + headingLength * Math.cos(robotHeadingRad);
//        double headingEndY = robotY + headingLength * Math.sin(robotHeadingRad);
//
//        fieldManager.setStyle(new Style("none", "red", 3.0));
//        fieldManager.moveCursor(robotX, robotY);
//        fieldManager.line(headingEndX, headingEndY);
//
//        // -------------------------------------------------------------
//        // 4. Send frame update to Panels dashboard
//        // -------------------------------------------------------------
//        fieldManager.update();
        drivePowers = new DrivePowers(
                0 - gamepad1.left_stick_y,
                0 - gamepad1.left_stick_x,
                0 - gamepad1.right_stick_x);
        robot.follower.manual(drivePowers);

//
//        if(gamepad1.left_bumper){
//            DrivePowers lockedPowers;
//            if(robot.follower.pose().y() <= 70){
//                lockedPowers = ManualDrive.headingLock(
//                        robot.follower,
//                        new PIDController(p,0,0),
//                        drivePowers,
//                        Math.toRadians(270)
//                );
//            } else {
//                lockedPowers = ManualDrive.headingLock(
//                        robot.follower,
//                        new PIDController(p,0,0),
//
//                        drivePowers,
//                        Math.toRadians(90)
//                );
//            }
//            ManualDrive.driveOrHold(
//                    robot.follower,
//                    lockedPowers
//            );
//        } else {
//            ManualDrive.driveOrHold(
//                    robot.follower,
//                    drivePowers
//            );
//        }

        if(gamepad1.y) {
            robot.shooter.spinUp();
            robot.intake.intake();
        }else if(gamepad1.dpad_left){
            robot.shooter.out();
        }
        else {
            robot.shooter.spinDown();
            robot.intake.stopIntake();
        }

        if(gamepad1.right_trigger > 0.1){
            robot.intake.intake();
        } else if (gamepad1.left_trigger > 0.1) {
            robot.intake.reverse();
        } else {
           // robot.intake.stopIntake();
        }
        robot.panelsTelemetry.addData("fly speed:", robot.shooter.fly.getVelocity());
        robot.panelsTelemetry.addData("fly target:", robot.shooter.TARGET_SPEED);
        robot.panelsTelemetry.update();
        updatePidTuning();

        if(gamepad1.dpad_down || (!pidTuningMode && gamepad2.dpad_down)){
            robot.intake.lowerFlower();
        } else if (gamepad1.dpad_up || (!pidTuningMode && gamepad2.dpad_up)){
            robot.intake.raiseFlower();
        }

        robot.addData("PID tuning", pidTuningMode
                ? "ON - " + selectedPidGain + " (A=P, B=I, X=D, Y=F, dpad +/-)"
                : "OFF (gamepad2 right stick button toggles)");
        robot.addData("Shooter PIDF", String.format("%.6f / %.6f / %.6f / %.6f",
                LauncherConfig.p, LauncherConfig.i, LauncherConfig.d, LauncherConfig.f));
        robot.addData("Robot Pose: ",robot.getRobotPose());
        robot.addData("Follower Headding: ",Math.toDegrees(robot.follower.pose().heading()));
        robot.addData("Follower Pose: ",robot.follower.pose());
        robot.addData("path:",robot.follower.currentPath() != null ? robot.follower.currentPath() : "null");
        robot.addData("fly speed: ",robot.shooter.fly.getVelocity());
        robot.updateTelemetry();
    }

    private void updatePidTuning() {
        if (gamepad2.right_stick_button && !previousTuningToggle) {
            pidTuningMode = !pidTuningMode;
        }

        boolean aPressed = gamepad2.a && !previousA;
        boolean bPressed = gamepad2.b && !previousB;
        boolean xPressed = gamepad2.x && !previousX;
        boolean yPressed = gamepad2.y && !previousY;
        boolean dpadUpPressed = gamepad2.dpad_up && !previousDpadUp;
        boolean dpadDownPressed = gamepad2.dpad_down && !previousDpadDown;

        if (pidTuningMode) {
            if (aPressed) {
                selectedPidGain = PidGain.P;
            } else if (bPressed) {
                selectedPidGain = PidGain.I;
            } else if (xPressed) {
                selectedPidGain = PidGain.D;
            } else if (yPressed) {
                selectedPidGain = PidGain.F;
            } else if (dpadUpPressed && gamepad2.ps) {
                adjustSelectedPidGain(100);
            } else if (dpadDownPressed && gamepad2.ps) {
                adjustSelectedPidGain(-100);
            }else if (dpadUpPressed) {
            adjustSelectedPidGain(1);
        } else if (dpadDownPressed) {
            adjustSelectedPidGain(-1);}
        }

        previousTuningToggle = gamepad2.right_stick_button;
        previousA = gamepad2.a;
        previousB = gamepad2.b;
        previousX = gamepad2.x;
        previousY = gamepad2.y;
        previousDpadUp = gamepad2.dpad_up;
        previousDpadDown = gamepad2.dpad_down;
    }

    private void adjustSelectedPidGain(double direction) {
        switch (selectedPidGain) {
            case P:
                LauncherConfig.p = Math.max(0, LauncherConfig.p + direction * 0.01);
                break;
            case I:
                LauncherConfig.i = Math.max(0, LauncherConfig.i + direction * 0.01);
                break;
            case D:
                LauncherConfig.d = Math.max(0, LauncherConfig.d + direction * 0.01);
                break;
            case F:
                LauncherConfig.f = Math.max(0, LauncherConfig.f + direction * 0.01);
                break;
        }
    }
}
