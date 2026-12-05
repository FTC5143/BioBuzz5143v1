package org.firstinspires.ftc.teamcode.xcentrics.OpModes.Auto.Comp;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.xcentrics.paths.RedAutoPaths;

@Autonomous(name = "Shoot and Park Red", group = "Red")
public class ShootAndParkRed extends ShootAndParkBase {
    private final RedAutoPaths paths = new RedAutoPaths();

    @Override protected Pose getStartPose() { return paths.startPose(); }
    @Override protected Path getParkPath() { return paths.parkPath(); }
}