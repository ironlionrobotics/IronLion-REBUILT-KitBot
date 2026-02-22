package frc.robot.subsystems;

import java.util.function.DoubleSupplier;

// Importamos AMBOS tipos de controladores de la librería Phoenix 5
import com.ctre.phoenix.motorcontrol.can.WPI_TalonSRX;
import com.ctre.phoenix.motorcontrol.can.WPI_VictorSPX;
import com.ctre.phoenix.motorcontrol.NeutralMode;
import com.ctre.phoenix.motorcontrol.InvertType;

import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import static frc.robot.Constants.DriveConstants.*;

public class CANDriveSubsystem extends SubsystemBase {
  // IZQUIERDA: 1 Talon SRX (Líder) + 1 Victor SPX (Seguidor)
  private final WPI_TalonSRX rightLeader;   // <--- CAMBIADO A TALON
  private final WPI_VictorSPX rightFollower;

  // DERECHA: 2 Victor SPX
  private final WPI_VictorSPX leftLeader;
  private final WPI_VictorSPX leftFollower; // <--- CAMBIADO A VICTOR

  private final DifferentialDrive drive;

  public CANDriveSubsystem() {
    // 1. Inicializar Hardware
    // Asumimos que el ID del Talon es el LEFT_LEADER_ID
    leftLeader = new WPI_VictorSPX(LEFT_LEADER_ID); 
    leftFollower = new WPI_VictorSPX(LEFT_FOLLOWER_ID);
    
    rightLeader = new WPI_TalonSRX(RIGHT_LEADER_ID);
    rightFollower = new WPI_VictorSPX(RIGHT_FOLLOWER_ID);

    // 2. Configurar a valores de fábrica (buena práctica)
    leftLeader.configFactoryDefault();
    leftFollower.configFactoryDefault();
    rightLeader.configFactoryDefault();
    rightFollower.configFactoryDefault();

    // 3. Modo Brake (Freno) para que el robot no se deslice
    leftLeader.setNeutralMode(NeutralMode.Brake);
    leftFollower.setNeutralMode(NeutralMode.Brake);
    rightLeader.setNeutralMode(NeutralMode.Brake);
    rightFollower.setNeutralMode(NeutralMode.Brake);

    // 4. Configurar Seguidores (Followers)
    // El Victor de la izq sigue al Talon de la izq
    leftFollower.follow(leftLeader);
    // El Victor de la der sigue al Victor de la der
    rightFollower.follow(rightLeader);

    // 5. Inversiones (OJO AQUÍ: Estándar del KitBot)
    // En el KitBot estándar, los motores se miran de frente.
    // Usualmente invertimos la DERECHA para que "Adelante" sea realmente adelante.
    
    leftLeader.setInverted(false); // Izquierda NO invertida
    leftFollower.setInverted(InvertType.FollowMaster); // Copia al líder
    
    rightLeader.setInverted(true); // Derecha SI invertida
    rightFollower.setInverted(InvertType.FollowMaster); // Copia al líder

    // 6. Inicializar DifferentialDrive
    // IMPORTANTE: DifferentialDrive maneja la inversión de giro automáticamente para girar,
    // pero necesita que setInverted esté bien configurado para ir recto.
    drive = new DifferentialDrive(leftLeader, rightLeader);
  }

  @Override
  public void periodic() {
    // Se ejecuta cada 20ms
  }

  public Command driveArcade(DoubleSupplier xSpeed, DoubleSupplier zRotation) {
    return this.run(
        // xSpeed = Avance/Retroceso, zRotation = Giro
        () -> drive.arcadeDrive(xSpeed.getAsDouble(), zRotation.getAsDouble()));
  }
}