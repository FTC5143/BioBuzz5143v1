package org.firstinspires.ftc.teamcode.xcentrics.paths;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class BlueAutoPaths {

    public static PoseFactory poseFactory = PoseFactory.degrees().mirrorX(70.75).mirrorY(70.75);

    private final Pose start = poseFactory.of(56, 8, 270);
    private final Pose path1 = poseFactory.of(8.7739, 9.2683, 270);
    private final Pose path1Control1 = poseFactory.of(25.2837, 28.9957, 0);
    private final Pose point2 = poseFactory.of(58.9371, 118.9483, 270);
    private final Pose point2Control1 = poseFactory.of(19.2855, 116.6621, 0);
    private final Pose point3 = poseFactory.of(59.511, 132.9399, 90);
    private final Pose point4 = poseFactory.of(46.69, 126.8416, 90);
    private final Pose point4Control1 = poseFactory.of(54.6133, 107.4286, 0);
    private final Pose point5 = poseFactory.of(46.5477, 129.8295, 90);
    private final Pose point6 = poseFactory.of(12.5906, 120.1545, 90);

    public Pose startPose() {
        return start;
    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).constant(path1);
    }

    public Path path2() {
        return Paths.curve(path1, point2Control1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4).constant(point4);
    }

    public Path path5() {
        return Paths.line(point4, point5).constant(point5);
    }

    public Path path6() {
        return Paths.line(point5, point6).constant(point6);
    }
}
