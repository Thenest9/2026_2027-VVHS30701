
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * This file contains a minimal example of a Linear "OpMode". An OpMode is a 'program' that runs
 * in either the autonomous or the TeleOp period of an FTC match. The names of OpModes appear on
 * the menu of the FTC Driver Station. When an selection is made from the menu, the corresponding
 * OpMode class is instantiated on the Robot Controller and executed.
 *
 * Remove the @Disabled annotation on the next line or two (if present) to add this OpMode to the
 * Driver Station OpMode list, or add a @Disabled annotation to prevent this OpMode from being
 * added to the Driver Station.
 */
@TeleOp(name = "ShooterTest")
public class ShooterTest extends LinearOpMode {
    ElapsedTime runtime = new ElapsedTime();
    DcMotorEx shooterL;
    DcMotorEx shooterR;

    double lowVelo = 900;
    double highVelo = 1500;

    double curTargetVelo = highVelo;


    double F =0;
    double P = 0;

    double[] stepSizes= {10.0,1.0, 0.1, 0.001, 0.001};

    int stepIndex=0;


    @Override
    public void runOpMode() {

        shooterR = hardwareMap.get(DcMotorEx.class, "shooterR");
        shooterL = hardwareMap.get(DcMotorEx.class, "shooterL");

        shooterL.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterR.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P,0,0, F);

        shooterL.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        shooterR.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);




        telemetry.addData("Status", "Initialized");
        telemetry.update();
        // Wait for the game to start (driver presses PLAY)
        waitForStart();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            telemetry.addData("Status", "Running");
            telemetry.update();
//
//            if(gamepad1.right_trigger>0)
//            {
//                shooterL.setVelocity(400);//maximum
//                shooterR.setVelocity(400);//maximum
//            }
//            else
//            {
//                shooterL.setVelocity(0);
//                shooterR.setVelocity(0);
//            }

            if(gamepad1.triangleWasPressed())
            {
                if(curTargetVelo == highVelo)
                {
                    curTargetVelo = lowVelo;
                }
                else
                {
                    curTargetVelo = highVelo;
                }
            }
            if(gamepad1.circleWasPressed())
            {
                stepIndex = (stepIndex+1) & stepSizes.length;
            }

            if(gamepad1.dpadLeftWasPressed())
            {
                F += stepSizes[stepIndex];

            }
            if (gamepad1.dpadRightWasPressed())
            {
                F -= stepSizes[stepIndex];
            }

            if(gamepad1.dpadUpWasPressed())
            {
                P += stepSizes[stepIndex];
            }
            if(gamepad1.dpadDownWasPressed())
            {
                P -= stepSizes[stepIndex];
            }

            //set new PIDF
            pidfCoefficients = new PIDFCoefficients(P,0,0, F);

            shooterL.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
            shooterR.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

            shooterR.setVelocity(curTargetVelo);
            shooterL.setVelocity(curTargetVelo);

            double currentVeloR = shooterR.getVelocity();
            double currentVeloL = shooterL.getVelocity();
            double errorL = curTargetVelo - currentVeloL;
            double errorR = curTargetVelo - currentVeloR;

            telemetry.addData("Target Velocity", curTargetVelo);
            telemetry.addData("Current Velocity Left", currentVeloL);
            telemetry.addData("Current Velocity Right", currentVeloR);
            telemetry.addData("Error Right", errorL);
            telemetry.addData("Error Left", errorR);
            telemetry.addData("Tuning P: ", P);
            telemetry.addData("Tuning F: ", F);
            telemetry.addData("Step Size", stepSizes[stepIndex]);


        }
    }
}
