import fs2.text
import fs2.io.file.{Files, Path}
import cats.effect.{IO, IOApp}
import java.sql.{DriverManager, PreparedStatement}
import java.time.LocalDate

object InyectarRedesSocialesOracle extends IOApp.Simple {

  // ===== CONEXIÓN ORACLE =====
  val url = "jdbc:oracle:thin:@localhost:1521:xe"
  val user = "CARLOS"
  val password = "examplee"

  // ===== CSV =====
  val RUTA_CSV = "src/main/resources/data/redes_sociales.csv"

  case class RedSocial(
                        id: Int,
                        nombreUsuario: String,
                        plataforma: String,
                        seguidores: Int,
                        siguiendo: Int,
                        publicaciones: Int,
                        meGustaPromedio: Int,
                        comentariosPromedio: Int,
                        esInfluencer: String,
                        fechaRegistro: LocalDate
                      )

  def leerCSV(ruta: String): IO[List[RedSocial]] =
    Files[IO].readAll(Path(ruta))
      .through(text.utf8.decode)
      .through(text.lines)
      .drop(1)
      .filter(_.nonEmpty)
      .map(_.trim)
      .map { linea =>
        val c = linea.split(",").map(_.trim)
        RedSocial(
          c(0).toInt,
          c(1),
          c(2),
          c(3).toInt,
          c(4).toInt,
          c(5).toInt,
          c(6).toInt,
          c(7).toInt,
          c(8),
          LocalDate.parse(c(9))
        )
      }
      .compile
      .toList

  def insertar(datos: List[RedSocial]): IO[Unit] = IO.blocking {
    Class.forName("oracle.jdbc.driver.OracleDriver")

    val conn = DriverManager.getConnection(url, user, password)
    conn.setAutoCommit(false)

    val sql =
      """
        INSERT INTO redes_sociales
        (id, nombre_usuario, plataforma, seguidores, siguiendo,
         publicaciones, me_gusta_promedio, comentarios_promedio,
         es_influencer, fecha_registro)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
      """

    val ps: PreparedStatement = conn.prepareStatement(sql)

    datos.foreach { r =>
      ps.setInt(1, r.id)
      ps.setString(2, r.nombreUsuario)
      ps.setString(3, r.plataforma)
      ps.setInt(4, r.seguidores)
      ps.setInt(5, r.siguiendo)
      ps.setInt(6, r.publicaciones)
      ps.setInt(7, r.meGustaPromedio)
      ps.setInt(8, r.comentariosPromedio)
      ps.setString(9, r.esInfluencer)
      ps.setDate(10, java.sql.Date.valueOf(r.fechaRegistro))
      ps.addBatch()
    }

    ps.executeBatch()
    conn.commit()
    ps.close()
    conn.close()
  }

  override def run: IO[Unit] =
    for {
      datos <- leerCSV(RUTA_CSV)
      _ <- IO.println(s"Leídas ${datos.length} filas del CSV")
      _ <- insertar(datos)
      _ <- IO.println(" Datos insertados correctamente en Oracle")
    } yield ()
}
