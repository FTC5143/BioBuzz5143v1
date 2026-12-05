package org.firstinspires.ftc.teamcode.xcentrics.OpModes.Auto.Comp;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.xcentrics.paths.BlueAutoPaths;
import org.firstinspires.ftc.teamcode.xcentrics.paths.BlueAutoPaths1;

@Autonomous(name = "Shoot and Park Blue", group = "Blue")
public class ShootAndParkBlue extends ShootAndParkBase {
    private final BlueAutoPaths1 paths = new BlueAutoPaths1();

    @Override protected Pose getStartPose() { return paths.startPose(); }
    @Override protected Path getParkPath() { return paths.parkPath(); }
}