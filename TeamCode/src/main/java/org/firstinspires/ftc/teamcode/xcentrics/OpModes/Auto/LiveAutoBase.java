package org.firstinspires.ftc.teamcode.xcentrics.OpModes.Auto;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.xcentrics.robots.LiveRobot;

public abstract class LiveAutoBase extends LinearOpMode {

    protected LiveRobot robot;

    private Pose lastStuckPose = new Pose(0, 0, 0);
    private double stuckStartTime = 0;
    protected boolean isParkingEmergency = false;

    @Override
    public void runOpMode() {
        robot = new LiveRobot(this);
        robot.startup();
        on_init();
        waitForStart();
        resetRuntime();
        stuckStartTime = getRuntime();
        if (robot.follower != null) {
            lastStuckPose = robot.follower.pose();
        }
        on_start();

        while (opModeIsActive() && !isStopRequested() && isStarted()) {
            checkFailsafes();
            on_loop();
            if (robot.follower != null) {
                robot.follower.update();
            }
            robot.update();
        }
        on_stop();
        robot.shutdown();
    }

    private void checkFailsafes() {
        if (robot == null || robot.follower == null) return;

        double currentTime = getRuntime();

        // 1. Stuck Failsafe: Abort current path after 3 seconds of no movement
        if (robot.follower.isBusy()) {
            Pose currentPose = robot.follower.pose();
            double distMoved = Math.hypot(currentPose.x() - lastStuckPose.x(), currentPose.y() - lastStuckPose.y());
            if (distMoved > 0.5) {
                lastStuckPose = currentPose;
                stuckStartTime = currentTime;
            } else if (currentTime - stuckStartTime >= 3.0) {
                // Robot stuck for >= 3 seconds, abort current path!
                robot.follower.stop();
                robot.addWarning("STUCK DETECTED: Aborted path after 3s stationary");
                stuckStartTime = currentTime;
                lastStuckPose = currentPose;
            }
        } else {
            lastStuckPose = robot.follower.pose();
            stuckStartTime = currentTime;
        }

        // 2. Emergency Park Failsafe: 5 seconds left in autonomous (25s elapsed)
        if (currentTime >= 25.0 && !isParkingEmergency) {
            isParkingEmergency = true;
            robot.follower.stop();
            robot.shooter.spinDown();
            robot.intake.raiseFlower();
            triggerParkFailsafe();
        }
    }

    /**
     * Called when 5 seconds remain in auto (or emergency park triggered).
     * Subclasses can override to implement OpMode-specific parking logic.
     */
    protected void triggerParkFailsafe() {
        // Default no-op, overridden by subclasses
    }

    // Called when init is pressed, runs once
    public abstract void on_init();
    // Called when start is pressed, runs once
    public abstract void on_start();

    // Called when stop is pressed, runs once
    public abstract void on_stop();
    // looped
    public abstract void on_loop();

    protected void halt(double seconds) {
        double startHalt = getRuntime();
        while (getRuntime() - startHalt < seconds && opModeIsActive() && !isStopRequested()) {
            checkFailsafes();
            if (isParkingEmergency) {
                break; // Exit delay immediately when emergency parking at 5s remaining
            }
            if (robot.follower != null) {
                robot.follower.update();
            }
            robot.update();
        }
    }

    protected void followPath(Path p) {
        robot.follower.follow(p);
    }

    protected void followPath(Path p, boolean h) {
        robot.follower.follow(p);
    }
}