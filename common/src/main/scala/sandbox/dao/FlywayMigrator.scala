package sandbox.dao

import org.flywaydb.core.Flyway

object FlywayMigrator {
  def migrate(jdbcUrl: String, user: String, password: String): Unit =
    Flyway.configure()
      .dataSource(jdbcUrl, user, password)
      .locations("classpath:db/migration")
      .load()
      .migrate()

  def default(): Unit = migrate(
    "jdbc:postgresql://localhost:5433/postgres",
    "postgres",
    "postgres",
  )
}
