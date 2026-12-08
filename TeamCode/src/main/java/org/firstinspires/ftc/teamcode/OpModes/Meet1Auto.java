package org.firstinspires.ftc.teamcode.OpModes;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.math.Pose;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.RobotHardware;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.Transfer;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Meet1Auto", group = "Autonomous")
public class Meet1Auto extends LinearOpMode {

    //Declare Follower and Robot
    private Follower follower;
    RobotHardware robot;


    //Declare commands (these could be moved to robot hardware or subsystems)
    Command shooterOn = instant(() -> robot.shooter.shooterMode = Shooter.ShooterMode.FIXED);
    Command shooterOnAuto = instant(() -> robot.shooter.shooterMode = Shooter.ShooterMode.FORAUTO);
    Command shooterOff = instant(() -> robot.shooter.shooterMode = Shooter.ShooterMode.OFF);
    Command transferOn = instant(() -> robot.transfer.transferMode = Transfer.TransferMode.UP);
    Command transferDown = instant(() -> robot.transfer.transferMode = Transfer.TransferMode.DOWN);
    Command transferOff = instant(() -> robot.transfer.transferMode = Transfer.TransferMode.OFF);
    Command gateOpen = instant(() -> robot.transfer.gatePosition = Transfer.GATEOPEN);
    Command gateClose = instant(() -> robot.transfer.gatePosition = Transfer.GATECLOSE);
    Command flowerUp = instant(() -> robot.intake.flowerServoPosition = Intake.FLOWERUP);
    Command flowerDown = instant(() -> robot.intake.flowerServoPosition = Intake.FLOWERDOWN);
    Command intakeOn = instant(() -> robot.intake.intakeMode = Intake.IntakeMode.IN);
    Command intakeOutake = instant(() -> robot.intake.intakeMode = Intake.IntakeMode.OUT);


    // Build Autonomous routine using sequential or parallel commands
    public Command autoRoutine() {
        return sequential(
                flowerUp,
                shooterOn,
                intakeOn,
                transferOn,
                follow(follower, shootPreloads()),
                waitMs(2000),
                gateOpen,
                waitMs(2000),
                intakeOutake,
                transferDown,
                shooterOff,
                transferOff,
                gateClose,
                flowerDown,
                intakeOn,
                transferOn,
                follow(follower, intakefromflower()),
                waitMs(2300),
                shooterOn,
                //transferOn,
                follow(follower, shootFlower()),
                flowerUp,
                transferOn,
                gateOpen,
                waitMs(2000),
                intakeOutake,
                transferDown,
                flowerUp,
                shooterOff,
                transferOff,
                gateClose,
                intakeOn,
                transferOn,
                flowerDown,
                follow(follower, straight()),
                follow(follower, intakefromflower2()),
                waitMs(3000),
                shooterOn,
                follow(follower, shootFlower2()),
                waitMs(1000),
                flowerUp,
                transferOn,
                gateOpen,
                waitMs(2000),
                flowerUp,
                intakeOn,
                gateClose,
                shooterOff,
                transferOff,
                follow(follower, park())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        robot = new RobotHardware(this);
        robot.init();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            robot.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
        OpModeStorage.autonomousEndPose = follower.pose();
    }

    //Paste Code from Visualizer here
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55.4125, 7.8042, 90);
    private final Pose shootPreloads = poseFactory.of(55.2166, 19.157, 90);
    private final Pose intakefromflowerStart = poseFactory.of(55.2166, 19.157, 90);
    private final Pose intakefromflower = poseFactory.of(8.23, 49.93, 180); //9.8645, 46.659 //9.05, 47.89
    private final Pose intakefromflowerControl1 = poseFactory.of(32.921, 33.4992, 0);
    private final Pose shootFlowerStart = poseFactory.of(9.8645, 46.659, 180);
    private final Pose shootFlower = poseFactory.of(46.7938, 127.6355, 270);
    private final Pose shootFlowerControl1 = poseFactory.of(23.7111, 111.8637, 0);
    private final Pose straightStart = poseFactory.of(46.7938, 127.6355, 270);
    private final Pose straight = poseFactory.of(44.2625, 113.6236, 270);
    private final Pose intakefromflower2 = poseFactory.of(46.84, 127.99, 90); //46.638, 125.9403
    private final Pose shootFlower2Start = poseFactory.of(46.638, 125.9403, 270);
    private final Pose shootFlower2 = poseFactory.of(46.6756, 127.7375, 270);
    private final Pose park = poseFactory.of(10.5839, 116.1843, 0);
    private final Pose parkControl1 = poseFactory.of(32.2815, 112.3665, 0);


    public Path shootPreloads() {
        return Paths.line(start, shootPreloads).linear(start, shootPreloads);
    }

    public Path intakefromflower() {
        return Paths.curve(intakefromflowerStart, intakefromflowerControl1, intakefromflower).linear(intakefromflowerStart, intakefromflower);
    }

    public Path shootFlower() {
        return Paths.curve(shootFlowerStart, shootFlowerControl1, shootFlower).linear(shootFlowerStart, shootFlower);
    }

    public Path straight() {
        return Paths.line(straightStart, straight).linear(straightStart, straight);
    }

    public Path intakefromflower2() {
        return Paths.line(straight, intakefromflower2).constant(intakefromflower2);
    }

    public Path shootFlower2() {
        return Paths.line(shootFlower2Start, shootFlower2).linear(shootFlower2Start, shootFlower2);
    }

    public Path park() {
        return Paths.curve(shootFlower2, parkControl1, park).constant(park);
    }
}
