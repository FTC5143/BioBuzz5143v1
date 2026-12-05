package org.firstinspires.ftc.teamcode.xcentrics.components.live;

import com.bylazar.configurables.annotations.Configurable;

@Configurable
public class LauncherConfig {
    public static volatile double p = 40;
    public static volatile double i = 0;
    public static volatile double d = 0;
    public static volatile double f = 12.5;
    public static volatile double speed = 1120;
    public static double WINDMILL_POWER = 0.5;
}