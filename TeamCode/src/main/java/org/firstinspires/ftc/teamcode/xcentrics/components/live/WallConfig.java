package org.firstinspires.ftc.teamcode.xcentrics.components.live;


import com.bylazar.configurables.annotations.Configurable;

@Configurable
public class WallConfig {
    public static volatile double kP = 0;
    public static volatile double kI = 0;
    public static volatile double kD = 0;
    public static volatile int target = 0;
}
