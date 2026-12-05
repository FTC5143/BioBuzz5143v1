package org.firstinspires.ftc.teamcode.xcentrics.robots;


import com.bylazar.field.FieldManager;
import com.bylazar.field.PanelsField;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.pedroPathing.FollowerPIDConfig;
import org.firstinspires.ftc.teamcode.xcentrics.components.live.Shooter;
import org.firstinspires.ftc.teamcode.xcentrics.components.live.Wall;
import org.firstinspires.ftc.teamcode.xcentrics.components.live.intake;


import java.util.concurrent.TimeUnit;


public class LiveRobot extends Robot{
    public Follower follower;
    public Shooter shooter;
    public intake intake;
    public Wall wall;

    public static Pose lastPose = new Pose(0,0,Math.toRadians(0));
    {
        name = "BUMBULBEE";
    }

    public LiveRobot(LinearOpMode opMode) {
        super(opMode);
        follower    = Constants.create(opMode.hardwareMap);
        intake = new intake(this);
        shooter = new Shooter(this);
        wall = new Wall(this);
    }


    @Override
    public void update(){
        super.update();
        FollowerPIDConfig.updateFollowerPID(follower);
        follower.update();
        lastPose = follower.pose();
        drawRobotToPanels();
    }
    public void startup(){
        super.startup();
        isRed = true;
    }
    @Override
    public  void updateTelemetry(){
        super.updateTelemetry();
    }
    public void setLastPose(Pose p){
        lastPose = p;
    }
    public Pose getLastPose(){
        return lastPose;
    }

    /**
     * Get current robot pose from vision or follower
     */
    public Pose getRobotPose() {
        return follower.pose();
    }

    /**
     * Draws the robot's current position, body (circle), and heading vector (line)
     * on FTC Panels Field View.
     */
    public void drawRobotToPanels() {
        if (follower == null) return;

        Pose currentPose = follower.pose();
        double x = currentPose.x();
        double y = currentPose.y();
        double heading = currentPose.heading();

        FieldManager field = PanelsField.INSTANCE.getField();
        field.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());

        // 1. Draw Robot Body (Blue circle with white outline, 9" radius for 18x18" robot)
        field.setStyle("blue", "white", 2.0);
        field.moveCursor(x, y);
        field.circle(9.0);

        // 2. Draw Robot Heading Vector (Red line extending from center)
        double headingLength = 12.0;
        double endX = x + headingLength * Math.cos(heading);
        double endY = y + headingLength * Math.sin(heading);

        field.setStyle("transparent", "red", 3.0);
        field.moveCursor(x, y);
        field.line(endX, endY);

        // 3. Dispatch frame update to Panels Field View
        field.update();
    }
    private volatile long startTime = 0; // in nanoseconds
    public void halt(double seconds) {
        resetRuntime();
        while (getRuntime() < seconds) {
            update();
        }
    }
    public double getRuntime() {
        final double NANOSECONDS_PER_SECOND = TimeUnit.SECONDS.toNanos(1);
        return (System.nanoTime() - startTime) / NANOSECONDS_PER_SECOND;
    }
    public void resetRuntime() {
        startTime = System.nanoTime();
    }
}
