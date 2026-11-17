package org.firstinspires.ftc.teamcode.xcentrics.robots;


import com.bylazar.configurables.annotations.Configurable;

@Configurable
public class RobotConfig {
    public static volatile int COMPONENT_UPDATE_CYCLE = 1;
    public static volatile int BULK_READ_1_CYCLE = 1;
    public static volatile int BULK_READ_2_CYCLE = 5;
    public static volatile int TELEMETRY_CYCLE = 40;
    public static volatile int FREQ_CHECK_CYCLE = 40;
}
