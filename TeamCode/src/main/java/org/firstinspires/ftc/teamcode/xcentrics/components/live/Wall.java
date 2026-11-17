package org.firstinspires.ftc.teamcode.xcentrics.components.live;

import com.pedropathing.controllers.PIDController;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;


import org.firstinspires.ftc.teamcode.xcentrics.components.Component;
import org.firstinspires.ftc.teamcode.xcentrics.robots.LiveRobot;
import org.firstinspires.ftc.teamcode.xcentrics.robots.Robot;
import org.firstinspires.ftc.teamcode.xcentrics.util.qus.DcMotorQUS;
public class Wall extends Component {
    private DcMotorQUS wall;
    private final PIDController pid = new PIDController(WallConfig.kP, WallConfig.kI, WallConfig.kD);
    public Wall(LiveRobot robot) {
        super(robot);
    }

    public void registerHardware(HardwareMap hardwareMap){
        wall = new DcMotorQUS(hardwareMap.get(DcMotorEx.class,"Wall"));

        super.registerHardware(hardwareMap);
    }

    public void startup(){

        super.startup();
    }

    @Override
    public void update(LinearOpMode opmode){
        super.update(opmode);
        pid.kP = WallConfig.kP;
        pid.kI = WallConfig.kI;
        pid.kD = WallConfig.kD;
        double error = WallConfig.target - wall.motor.getCurrentPosition();
        wall.queue_power(pid.calculate(WallConfig.target, error));
        wall.update();
    }

    public void updateTelemetry(){
        super.updateTelemetry(telemetry);
    }
}
