package org.firstinspires.ftc.teamcode.xcentrics.OpModes.Auto.basic;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Configurable
@Autonomous(name = "Basic")
public class basic extends LinearOpMode {

    public static long sleep = 500;
    @Override
    public void runOpMode() {

        DcMotor Fl = hardwareMap.get(DcMotor.class,"FL"),Bl = hardwareMap.get(DcMotor.class,"BL"),Br = hardwareMap.get(DcMotor.class,"BR"),Fr = hardwareMap.get(DcMotor.class,"FR");

        waitForStart();
        Fl.setPower(0.25);
        Bl.setPower(0.25);
        Br.setPower(-0.25);
        Fr.setPower(-0.25);
        sleep(sleep);
        Fl.setPower(0);
        Bl.setPower(0);
        Br.setPower(0);
        Fr.setPower(0);
    }


}
