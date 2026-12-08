package org.firstinspires.ftc.teamcode.Subsystems;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;
import static java.lang.Thread.sleep;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.Telemetry;


public class Shooter{
    private OpMode myOpMode = null;

    //lift motors
    public DcMotorEx rightShooter = null;
    public DcMotorEx leftShooter = null;

    public double revolutions_per_minute = 1200; //1100
    static final double TICKS_PER_REVOLUTION = 103.8;
    double ticks_per_second;

    public double revolutions_per_minuteAUTO = 1300;

    public enum ShooterMode {
        AUTO,
        FORAUTO,
        FIXED,
        OFF,
    }

    public ShooterMode shooterMode = ShooterMode.OFF;

    public Shooter(OpMode opmode) {
        myOpMode = opmode;
    }

    public void init() {
        rightShooter = myOpMode.hardwareMap.get(DcMotorEx.class, "rightLauncher");
        leftShooter = myOpMode.hardwareMap.get(DcMotorEx.class, "leftLauncher");


        rightShooter.setDirection(DcMotorSimple.Direction.FORWARD);
        leftShooter.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void teleOp(){
        update();
    }

    public void update() {
        if(shooterMode == shooterMode.FIXED){
            ticks_per_second = revolutions_per_minute / 60 * TICKS_PER_REVOLUTION;
            rightShooter.setVelocity(-ticks_per_second);
            leftShooter.setVelocity(-ticks_per_second);
        }else if(shooterMode == shooterMode.FORAUTO){
            ticks_per_second = revolutions_per_minuteAUTO/60 * TICKS_PER_REVOLUTION;
            rightShooter.setVelocity(-ticks_per_second);
            leftShooter.setVelocity(-ticks_per_second);
        }
        else if(shooterMode == shooterMode.OFF){
            rightShooter.setVelocity(0);
            leftShooter.setVelocity(0);
        }
        double leftMeasuredRPM = leftShooter.getVelocity() / TICKS_PER_REVOLUTION * 60;
        double rightMeasuredRPM = rightShooter.getVelocity() / TICKS_PER_REVOLUTION * 60;
        FtcDashboard dashboard = FtcDashboard.getInstance();
        Telemetry dashboardTelemetry = dashboard.getTelemetry();
        dashboardTelemetry.addData("Set RPM", revolutions_per_minute);
        dashboardTelemetry.addData("left RPM", -leftMeasuredRPM);
        dashboardTelemetry.addData("right RPM", -rightMeasuredRPM);
        myOpMode.telemetry.addData("Set RPM", revolutions_per_minute);
        myOpMode.telemetry.addData("leftMeasured RPM", leftMeasuredRPM);
        myOpMode.telemetry.addData("rightMeasured RPM", rightMeasuredRPM);
        dashboardTelemetry.update();
    }


}