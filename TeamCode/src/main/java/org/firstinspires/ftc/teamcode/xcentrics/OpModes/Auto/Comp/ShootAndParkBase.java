package org.firstinspires.ftc.teamcode.xcentrics.OpModes.Auto.Comp;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.xcentrics.OpModes.Auto.LiveAutoBase;

public abstract class ShootAndParkBase extends LiveAutoBase {
    private int autoState = 0;
    private final ElapsedTime timer = new ElapsedTime();

    private static final double SHOOT_SECONDS = 7;
    private static final double PARK_TIMEOUT = 8.0;

    protected abstract Pose getStartPose();
    protected abstract Path getParkPath();

    @Override
    public void on_init() {
        robot.follower.setPose(getStartPose());
        autoState = 0;
    }

    @Override
    public void on_start() {
        robot.shooter.spinUp();
        robot.intake.intake();   // feeds the preloads into the shooter
        timer.reset();
    }

    @Override
    protected void triggerParkFailsafe() {
        if (autoState < 1) {
            robot.shooter.spinDown();
            followPath(getParkPath());
            autoState = 1;
            timer.reset();
        }
    }

    @Override
    public void on_stop() {
    }

    @Override
    public void on_loop() {
        switch (autoState) {
            case 0: // shoot preloads
                if (timer.seconds() >= SHOOT_SECONDS) {
                    robot.shooter.spinDown();
                    followPath(getParkPath());
                    autoState = 1;
                    timer.reset();
                }
                break;

            case 1: // drive to park
                if (!robot.follower.isBusy() || timer.seconds() > PARK_TIMEOUT) {
                    autoState = 2;
                }
                break;

            case 2: // done
                break;
        }

        robot.addData("Auto State: ", autoState);
        robot.addData("Follower Pose: ", robot.follower.pose());
        robot.addData("Follower Heading: ", Math.toDegrees(robot.follower.pose().heading()));
        robot.updateTelemetry();
    }
}