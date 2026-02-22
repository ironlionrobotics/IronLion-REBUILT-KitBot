// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

// Importaciones de CTRE Phoenix 5 (Coincide con tu DriveSubsystem)
import com.ctre.phoenix.motorcontrol.can.WPI_VictorSPX;
import com.ctre.phoenix.motorcontrol.NeutralMode;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import static frc.robot.Constants.FuelConstants.*;

public class CANFuelSubsystem extends SubsystemBase {
  // Definimos los motores como Victor SPX (o TalonSRX si usas ese para el lanzador)
  private final WPI_VictorSPX feederRoller;
  private final WPI_VictorSPX intakeLauncherRoller;

  /** Creates a new CANFuelSubsystem. */
  public CANFuelSubsystem() {
    // Inicializar motores con los IDs de Constants
    intakeLauncherRoller = new WPI_VictorSPX(INTAKE_LAUNCHER_MOTOR_ID);
    feederRoller = new WPI_VictorSPX(FEEDER_MOTOR_ID);

    // 1. Resetear a valores de fábrica para evitar configuraciones viejas
    intakeLauncherRoller.configFactoryDefault();
    feederRoller.configFactoryDefault();

    // 2. Configurar el modo Neutral (Brake para detenerse rápido, Coast para inercia)
    // Generalmente en lanzadores queremos que paren rápido por seguridad o control.
    intakeLauncherRoller.setNeutralMode(NeutralMode.Coast); // Coast suele ser mejor para lanzadores (launcher)
    feederRoller.setNeutralMode(NeutralMode.Brake);         // Brake es mejor para el alimentador (feeder)

    // 3. Inversión (Basado en tu código original: Launcher invertido)
    intakeLauncherRoller.setInverted(true);
    feederRoller.setInverted(false);

    /* NOTA SOBRE LIMITES DE CORRIENTE:
     * El Victor SPX no soporta "SmartCurrentLimit" por software de la misma forma que el SparkMax.
     * Si necesitas limitar corriente, hazlo desde el PDP/PDH o usa un Talon SRX.
     */

    // Poner valores por defecto en el Dashboard
    SmartDashboard.putNumber("Intaking feeder roller value", INTAKING_FEEDER_VOLTAGE);
    SmartDashboard.putNumber("Intaking intake roller value", INTAKING_INTAKE_VOLTAGE);
    SmartDashboard.putNumber("Launching feeder roller value", LAUNCHING_FEEDER_VOLTAGE);
    SmartDashboard.putNumber("Launching launcher roller value", LAUNCHING_LAUNCHER_VOLTAGE);
    SmartDashboard.putNumber("Spin-up feeder roller value", SPIN_UP_FEEDER_VOLTAGE);
  }

  // --- MÉTODOS DE CONTROL ---
  // WPI_VictorSPX soporta setVoltage(), así que la lógica se mantiene igual.

  public void intake() {
    feederRoller.setVoltage(SmartDashboard.getNumber("Intaking feeder roller value", INTAKING_FEEDER_VOLTAGE));
    intakeLauncherRoller.setVoltage(SmartDashboard.getNumber("Intaking intake roller value", INTAKING_INTAKE_VOLTAGE));
  }

  public void eject() {
    feederRoller.setVoltage(-1 * SmartDashboard.getNumber("Intaking feeder roller value", INTAKING_FEEDER_VOLTAGE));
    intakeLauncherRoller.setVoltage(-1 * SmartDashboard.getNumber("Intaking intake roller value", INTAKING_INTAKE_VOLTAGE));
  }

  public void launch() {
    feederRoller.setVoltage(SmartDashboard.getNumber("Launching feeder roller value", LAUNCHING_FEEDER_VOLTAGE));
    intakeLauncherRoller.setVoltage(SmartDashboard.getNumber("Launching launcher roller value", LAUNCHING_LAUNCHER_VOLTAGE));
  }

  public void stop() {
    feederRoller.stopMotor(); // Es mas seguro usar stopMotor() o setVoltage(0)
    intakeLauncherRoller.stopMotor();
  }

  public void spinUp() {
    feederRoller.setVoltage(-1 * SmartDashboard.getNumber("Spin-up feeder roller value", SPIN_UP_FEEDER_VOLTAGE));
    intakeLauncherRoller.setVoltage(SmartDashboard.getNumber("Launching launcher roller value", LAUNCHING_LAUNCHER_VOLTAGE));
  }

  // --- COMANDOS (Command Factories) ---
  
  public Command spinUpCommand() {
    return this.run(this::spinUp);
  }

  public Command launchCommand() {
    return this.run(this::launch);
  }

  // Nuevo comando útil: Parar
  public Command stopCommand() {
    return this.runOnce(this::stop);
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    
  }
}