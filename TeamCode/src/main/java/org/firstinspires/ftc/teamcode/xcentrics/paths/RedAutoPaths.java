package org.firstinspires.ftc.teamcode.xcentrics.paths;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class RedAutoPaths {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start         = poseFactory.of(56, 8, 90);
    private final Pose park          = poseFactory.of(10.9125, 96.4137, 90);
    private final Pose parkControl1  = poseFactory.of(23.1271, 37.0568, 0);

    public Pose startPose() {
        return start;
    }

    public Path parkPath() {
        return Paths.curve(start, parkControl1, park).constant(park);
    }
}