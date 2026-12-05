package org.firstinspires.ftc.teamcode.xcentrics.OpModes.Auto.Comp;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.xcentrics.OpModes.Auto.LiveAutoBase;
import org.firstinspires.ftc.teamcode.xcentrics.paths.BlueAutoPaths;

@Autonomous(name = "Two Tip Auto Blue", group = "Blue")
public class TwoTipBlue extends LiveAutoBase {
    private int autoState = 0;
    private final BlueAutoPaths paths = new BlueAutoPaths();
    private final ElapsedTime timer = new ElapsedTime();

    private static final double PATH_TIMEOUT = 8.0; // moves on if a path stalls

    private boolean pathDone() {
        return !robot.follower.isBusy() || timer.seconds() > PATH_TIMEOUT;
    }

    private void next() {
        autoState++;
        timer.reset();
    }

    @Override
    public void on_init() {
        robot.follower.setPose(paths.startPose());
        autoState = 0;
    }

    @Override
    public void on_start() {
        robot.shooter.spinUp();   // shoot preloads
        robot.intake.intake();
        timer.reset();
    }

    @Override
    protected void triggerParkFailsafe() {
        if (autoState < 10) {
            followPath(paths.path6());
            autoState = 10;
            timer.reset();
        }
    }

    @Override
    public void on_stop() {
    }

    @Override
    public void on_loop() {
        switch (autoState) {
            case 0: // shooting preloads (was halt(5))
                if (timer.seconds() >= 5) {
                    robot.shooter.spinDown();
                    robot.intake.intake();
                    followPath(paths.path1());
                    next();
                }
                break;

            case 1: // path1 finished, then brief intake pause
                if (pathDone()) next();
                break;

            case 2: // wait 1.5 s (was halt(1.5))
                if (timer.seconds() >= 1.5) {
                    followPath(paths.path2());
                    next();
                }
                break;

            case 3: // arrived at shoot spot
                if (pathDone()) {
                    robot.shooter.spinUp();
                    followPath(paths.path3());   // was flowerready()
                    next();
                }
                break;

            case 4: // shoot for 4 s, then flower approach
                if (timer.seconds() >= 4) {
                    robot.shooter.spinDown();
                    next();
                }
                break;

            case 5: // arrived at flower approach
                if (pathDone()) {
                    robot.intake.lowerFlower();
                    robot.intake.intake();
                    next();
                }
                break;

            case 6: // wait 1 s with flower lowered, then drive in
                if (timer.seconds() >= 1) {
                    followPath(paths.path4());
                    next();
                }
                break;

            case 7: // drive in, hold at least 3 s total (was halt(3))
                if (pathDone() && timer.seconds() >= 3) {
                    robot.intake.raiseFlower();
                    followPath(paths.path5());
                    next();
                }
                break;

            case 8: // arrived, shoot again
                if (pathDone()) {
                    robot.shooter.spinUp();
                    next();
                }
                break;

            case 9: // shoot for 4 s, then park
                if (timer.seconds() >= 4) {
                    robot.shooter.spinDown();
                    followPath(paths.path6());
                    next();
                }
                break;

            case 10: // parking
                if (pathDone()) next();
                break;

            case 11: // done
                break;
        }

        robot.addData("Auto State: ", autoState);
        robot.addData("Robot Pose: ", robot.getRobotPose());
        robot.addData("Follower Heading: ", Math.toDegrees(robot.follower.pose().heading()));
        robot.addData("Follower Pose: ", robot.follower.pose());
        robot.addData("path:", robot.follower.currentPath() != null ? robot.follower.currentPath() : "null");
        robot.updateTelemetry();

        // flower stays lowered only while states 6-7 are running
        if (autoState != 6 && autoState != 7) {
            robot.intake.raiseFlower();
        }
    }
}