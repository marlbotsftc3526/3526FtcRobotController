package org.firstinspires.ftc.teamcode.Subsystems;


import android.graphics.Color;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.util.ElapsedTime;

import com.qualcomm.robotcore.hardware.ColorSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Transfer {
    private OpMode myOpMode = null;

    public DcMotor transfer = null;
    public Servo gate = null;

    public static final double GATECLOSE = 0.75;
    public static final double GATEOPEN = 1;
    public double gatePosition = GATECLOSE;
    public static final double TRANSFERUP = 1; //1
    public static final double TRANSFERSLOW = 0.5;
    public static final double TRANSFERDOWN = -1;
    public static final double TRANSFERLAUNCH = 20;

    public NormalizedColorSensor colorSensor1 = null;
    public NormalizedColorSensor colorSensor2 = null;
    private DigitalChannel laserdistance1;
    private DigitalChannel laserdistance2;
    public boolean detectedlaser1;
    public boolean detectedlaser2;

    //color sensors get the color and hue
    final float[] hsvValues1 = new float[3];
    final float[] hsvValues2 = new float[3];
    NormalizedRGBA colors1;
    NormalizedRGBA colors2;


    public enum TransferMode{
        UP,
        DOWN,
        LAUNCH,
        SLOW,
        OFF
    }

    public TransferMode transferMode = TransferMode.OFF;
    public Transfer(OpMode opmode) {
        myOpMode = opmode;
    }

    public void init() {
        transfer = myOpMode.hardwareMap.get(DcMotor.class, "transfer");
        gate = myOpMode.hardwareMap.get(Servo.class, "gate");
        gate.setPosition(gatePosition);

        colorSensor1 = myOpMode.hardwareMap.get(NormalizedColorSensor.class, "colorSensor1");
        colorSensor2 = myOpMode.hardwareMap.get(NormalizedColorSensor.class, "colorSensor2");
        laserdistance1 = myOpMode.hardwareMap.get(DigitalChannel.class, "laserdistance1");
        laserdistance2 = myOpMode.hardwareMap.get(DigitalChannel.class, "laserdistance2");

        laserdistance1.setMode(DigitalChannel.Mode.INPUT);
        laserdistance2.setMode(DigitalChannel.Mode.INPUT);

    }

    public void update(){
        myOpMode.telemetry.addData("rgb1", hsvValues1[0]);
        myOpMode.telemetry.addData("rgb2", hsvValues2[0]);

        NormalizedRGBA colors = colorSensor1.getNormalizedColors();
        Color.colorToHSV(colors.toColor(), hsvValues1);
        myOpMode.telemetry.addLine()
                .addData("Red", "%.3f", colors.red)
                .addData("Green", "%.3f", colors.green)
                .addData("Blue", "%.3f", colors.blue);
        myOpMode.telemetry.addLine()
                .addData("Hue", "%.3f", hsvValues1[0])
                .addData("Saturation", "%.3f", hsvValues1[1])
                .addData("Value", "%.3f", hsvValues1[2]);

        NormalizedRGBA colors2 = colorSensor2.getNormalizedColors();
        Color.colorToHSV(colors2.toColor(), hsvValues2);
        myOpMode.telemetry.addLine()
                .addData("Red sensor 2", "%.3f", colors2.red)
                .addData("Green sensor 2", "%.3f", colors2.green)
                .addData("Blue sensor 2", "%.3f", colors2.blue);
        myOpMode.telemetry.addLine()
                .addData("Hue sensor 2", "%.3f", hsvValues2[0])
                .addData("Saturation sensor 2", "%.3f", hsvValues2[1])
                .addData("Value sensor 2", "%.3f", hsvValues2[2]);
        //read sensor state whether it detects or not
        detectedlaser1 = laserdistance1.getState();
        detectedlaser2 = laserdistance2.getState();


        if(detectedlaser2){
            myOpMode.telemetry.addLine("Third object detected!");
        }else{
            myOpMode.telemetry.addLine("Third object not detected :(");
        }

        if(detectedlaser1){
            myOpMode.telemetry.addLine("Fourth Object detected!");
        }else{
            myOpMode.telemetry.addLine("Fourth object not detected :(");
        }

        if (transferMode == TransferMode.UP){
            transfer.setPower(TRANSFERUP);
        }else if (transferMode == TransferMode.DOWN) {
            transfer.setPower(TRANSFERDOWN);
        }else if(transferMode == TransferMode.LAUNCH){
            transfer.setPower(TRANSFERLAUNCH);
        }else if (transferMode == TransferMode.OFF){
            transfer.setPower(0);
        }else if(transferMode == TransferMode.SLOW){
            transfer.setPower(TRANSFERSLOW);
        }
        gate.setPosition(gatePosition);
    }
}
