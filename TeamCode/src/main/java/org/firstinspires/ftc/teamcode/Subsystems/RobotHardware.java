package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

public class RobotHardware {
    private OpMode myOpMode = null;

    public Drivetrain drivetrain;
    public Intake intake;
    public Shooter shooter;
    public Transfer transfer;
    public LimeLight limelight;
    public Thread cameraThread;
    public Turret turret;


    public RobotHardware(OpMode opmode) {
        myOpMode = opmode;
    }


    public void init() {
        limelight = new LimeLight(myOpMode);
        limelight.init();

        drivetrain = new Drivetrain(myOpMode, limelight);
        drivetrain.init();

        transfer = new Transfer(myOpMode);
        transfer.init();

        intake = new Intake(myOpMode);
        intake.init();

        shooter = new Shooter(myOpMode);
        shooter.init();

        turret = new Turret (myOpMode);
        turret.init();

        myOpMode.telemetry.addData(">", "Hardware Initialized");
    }

    public void teleOp() {
        update();

        //Intake controls
        if(myOpMode.gamepad1.right_bumper || myOpMode.gamepad2.right_bumper){
            intake.intakeMode = Intake.IntakeMode.OUT;
            transfer.transferMode = Transfer.TransferMode.DOWN;
        }else if(myOpMode.gamepad1.left_bumper || myOpMode.gamepad2.left_bumper) {
            intake.intakeMode = Intake.IntakeMode.IN;
            transfer.transferMode = Transfer.TransferMode.UP;
        }else{
            intake.intakeMode = Intake.IntakeMode.OFF;
            transfer.transferMode = Transfer.TransferMode.SLOW;
        }

        //Gate controls
        if(myOpMode.gamepad1.right_trigger > 0.1 || myOpMode.gamepad2.right_trigger > 0.1){
            transfer.gatePosition = Transfer.GATEOPEN;
            transfer.transferMode = Transfer.TransferMode.UP;
            intake.intakeMode = Intake.IntakeMode.IN;
        }
        else{
            transfer.gatePosition = Transfer.GATECLOSE;
        }

        //Flower controls
        if(myOpMode.gamepad1.a || myOpMode.gamepad2.a){
            intake.flowerServoPosition = Intake.FLOWERDOWN;
        }
        else if(myOpMode.gamepad1.b || myOpMode.gamepad2.b){
            intake.flowerServoPosition = Intake.FLOWERUP;
        }

        //Shooter controls
        if(myOpMode.gamepad1.x){
            shooter.shooterMode = Shooter.ShooterMode.FIXED;
        }else if(myOpMode.gamepad1.y){
            shooter.shooterMode = Shooter.ShooterMode.OFF;
        }

        //Shooter Velocity Tuning
        if(myOpMode.gamepad2.dpad_left){
            shooter.revolutions_per_minute-=50;
        }else if(myOpMode.gamepad2.dpad_right){
            shooter.revolutions_per_minute+=50;
        }

        //Turret controls
        if(myOpMode.gamepad1.dpad_up){
            turret.turretMode = Turret.TurretMode.MANUAL;
        }else if(myOpMode.gamepad1.dpad_down){
            turret.turretMode = Turret.TurretMode.AUTO;
        }
        /*
            if (myOpMode.gamepad1.dpad_left) {
                turret.turretMode = Turret.TurretMode.COUNTERCLOCKWISE;
            } else if (myOpMode.gamepad1.dpad_right) {
                turret.turretMode = Turret.TurretMode.CLOCKWISE;
            } else {
                turret.turretMode = Turret.TurretMode.FIXED;
            }
         */



    }

    public void update(){
        intake.update();
        shooter.update();
        transfer.update();
        turret.update();
    }

    public void stop(){
        //drivetrain.stop();
    }
}