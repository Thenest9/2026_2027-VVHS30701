
package org.firstinspires.ftc.teamcode;

import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.List;


@TeleOp(name="VvhsTeleOp")
public class VvhsTeleOp extends LinearOpMode {

    // Declare OpMode members for each of the 4 motors.
     ElapsedTime runtime = new ElapsedTime();
     DcMotor frontLeft = null;
     DcMotor backLeft = null;
     //declaring the motors as null instead of just leaving them blank is an ick
     DcMotor frontRight = null;
     DcMotor backRight = null;
     DcMotorEx shooterL;
     DcMotorEx shooterR;
     DcMotor intake =null;
     CRServo transferBlock;
     DcMotor turret=null;

    Limelight3A limelight;
    boolean autoAim = false;
    double speedModifier = 0.03;
    double degreeOfError = 4.0;

    double distanceMeters;
    double distanceInches;

    private GoBildaPinpointDriver pinpoint=null;

    @Override
    public void runOpMode() {

        //Init
        //Initialize all Wheel Motors
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");


        intake = hardwareMap.get(DcMotor.class, "intake");
        transferBlock = hardwareMap.get(CRServo.class, "transferBlock");
//        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

//        limelight = hardwareMap.get(Limelight3A.class, "limelight");
//        limelight.start();

        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);

        intake.setDirection(DcMotorSimple.Direction.REVERSE);


        shooterR = hardwareMap.get(DcMotorEx.class, "shooterR");
        shooterL = hardwareMap.get(DcMotorEx.class, "shooterL");

        shooterL.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterR.setMode(DcMotor.RunMode.RUN_USING_ENCODER);



        // Wait for the game to start (driver presses START)
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive())
        {

            mecanumDrive();


            if (gamepad1.left_trigger > 0.1 || gamepad2.left_trigger > 0.1)
            {
                intake.setPower(1);
            }
            else if(gamepad1.triangle || gamepad2.triangle)
            {
                intake.setPower(-0.4);
                shooterL.setVelocity(-1700);
                shooterR.setVelocity(-1700);

            }
            else
            {
                intake.setPower(0);
            }

            if(gamepad2.square)
            {
                transferBlock.setPower(-1);
            }
            else if(gamepad2.circle)
            {
                transferBlock.setPower((1));
            }
            else {
                transferBlock.setPower(0);
            }

//            telemetry.addData("Shooter: ", launcher.getVelocity());

            if (gamepad2.right_trigger > 0.1)
            {
                shooterR.setVelocity(-1700);
                shooterL.setVelocity(1700);
            }
            else
            {
                shooterR.setVelocity(0);
                shooterL.setVelocity(0);
            }

        }
    }

    public void mecanumDrive()
    {
        double max;

        // uses left joystick to go forward & strafe, and right joystick to rotate.
        // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
        double axial = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
        double lateral =  gamepad1.left_stick_x;
        double turn  =  gamepad1.right_stick_x;

        // Combine the joystick requests for each axis-motion to determine each wheel's power.
        // Set up a variable for each drive wheel to save the power level for telemetry.
        double frontLeftPower  = axial + lateral + turn;
        double frontRightPower = axial - lateral - turn;
        double backLeftPower   = axial - lateral + turn;
        double backRightPower  = axial + lateral - turn;

        // Normalize the values so no wheel power exceeds 100%
        // This ensures that the robot maintains the desired motion.
        max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));

        if (max > 1.0) {
            frontLeftPower  /= max;
            frontRightPower /= max;
            backLeftPower   /= max;
            backRightPower  /= max;
        }

        // Send calculated power to wheels
        frontLeft.setPower(frontLeftPower);
        frontRight.setPower(frontRightPower);
        backLeft.setPower(backLeftPower);
        backRight.setPower(backRightPower);

        // Show the elapsed game time and wheel power.
        telemetry.addData("Status", "Run Time: " + runtime.toString());
        telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
        telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
        telemetry.update();
    }

   
}
