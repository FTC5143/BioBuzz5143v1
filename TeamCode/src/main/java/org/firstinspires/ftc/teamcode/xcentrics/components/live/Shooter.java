package org.firstinspires.ftc.teamcode.xcentrics.components.live;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.xcentrics.components.Component;
import org.firstinspires.ftc.teamcode.xcentrics.robots.LiveRobot;
import org.firstinspires.ftc.teamcode.xcentrics.util.qus.CRServoQUS;

public class Shooter extends Component {

    public DcMotorEx fly;
    private CRServoQUS gate;
    private LiveRobot robot;
    public static volatile double TARGET_SPEED = 0;

    private double appliedP = Double.NaN;
    private double appliedI = Double.NaN;
    private double appliedD = Double.NaN;
    private double appliedF = Double.NaN;
    private long targetReachedTime = -1;

    public Shooter(LiveRobot robot) {
        super(robot);
        this.robot = robot;
    }

    @Override
    public void registerHardware(HardwareMap hwmap) {
        super.registerHardware(hwmap);
        fly = hwmap.get(DcMotorEx.class, "fly");
        gate = new CRServoQUS(hwmap.get(CRServo.class, "gate"));
    }

    @Override
    public void startup() {
        super.startup();
        fly.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        fly.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        applyVelocityPIDFCoefficients();
    }

    @Override
    public void update(LinearOpMode opmode) {
        super.update(opmode);
        applyVelocityPIDFCoefficients();

        if (Math.abs(fly.getVelocity() - TARGET_SPEED) < 50 && TARGET_SPEED != 0) {
            if (targetReachedTime == -1) {
                targetReachedTime = System.currentTimeMillis();
            }
            if (System.currentTimeMillis() - targetReachedTime >= 200) {
                gate.queue_power(LauncherConfig.WINDMILL_POWER);
            } else {
                gate.queue_power(0);
            }
        } else {
            targetReachedTime = -1;
            gate.queue_power(0);
        }

        if (TARGET_SPEED > -1) {
            fly.setVelocity(TARGET_SPEED);
        } else {
            fly.setPower(-0.5);
        }
        gate.update();
    }

    @Override
    public void updateTelemetry(Telemetry telemetry) {
        if (robot != null && robot.panelsTelemetry != null) {
            robot.panelsTelemetry.addData("fly target:", TARGET_SPEED);
            robot.panelsTelemetry.addData("fly speed: ", fly.getVelocity());
            robot.panelsTelemetry.addData("p: ", LauncherConfig.p);
            robot.panelsTelemetry.addData("i: ", LauncherConfig.i);
            robot.panelsTelemetry.addData("d: ", LauncherConfig.d);
            robot.panelsTelemetry.addData("f: ", LauncherConfig.f);
            if (gate != null && gate.servo != null) {
                robot.panelsTelemetry.addData("gate power: ", gate.servo.getPower());
            }
        }
        super.updateTelemetry(telemetry);
    }

    public void shutdown() {

    }

    private void applyVelocityPIDFCoefficients() {
        double p = LauncherConfig.p;
        double i = LauncherConfig.i;
        double d = LauncherConfig.d;
        double f = LauncherConfig.f;

        if (p != appliedP || i != appliedI || d != appliedD || f != appliedF) {
            fly.setVelocityPIDFCoefficients(p, i, d, f);
            appliedP = p;
            appliedI = i;
            appliedD = d;
            appliedF = f;
        }
    }

    public void spinUp() {
        TARGET_SPEED = LauncherConfig.speed;
    }

    public void spinDown() {
        TARGET_SPEED = 0;
    }

    public void out() {
        TARGET_SPEED = -100;
    }
}