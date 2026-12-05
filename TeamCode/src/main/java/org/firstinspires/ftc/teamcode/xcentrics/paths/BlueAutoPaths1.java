package org.firstinspires.ftc.teamcode.xcentrics.paths;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class BlueAutoPaths1 {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start         = poseFactory.of(88, 8, 270);
    private final Pose park          = poseFactory.of(133.0875, 96.4137, 270);
    private final Pose parkControl1  = poseFactory.of(120.8729, 37.0568, 0);

    public Pose startPose() {
        return start;
    }

    public Path parkPath() {
        return Paths.curve(start, parkControl1, park).constant(park);
    }
}