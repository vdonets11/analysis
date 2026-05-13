package sandbox.dao

import sandbox.metadata.partition.Partition

import java.sql.{Connection, DriverManager}

class PostgresPartitionDao(jdbcUrl: String, user: String, password: String) extends PartitionDAO {

  private def connect(): Connection = {
    DriverManager.getConnection(jdbcUrl, user, password)
  }

  def read(partitionType: String, status: String): Option[Partition] = {
    val conn = connect()
    try {
      val ps = conn.prepareStatement(
        """SELECT id, partition, type, status
          |FROM partitions
          |WHERE type = ? AND status = ?
          |ORDER BY created_at ASC
          |LIMIT 1
        """.stripMargin
      )
      ps.setString(1, partitionType)
      ps.setString(2, status)
      val rs = ps.executeQuery()
      if (rs.next())
        Some(
          Partition(
            id = rs.getString("id"),
            partition = rs.getString("partition"),
            `type` = rs.getString("type"),
            status = rs.getString("status")
          )
        )
      else
        None
    } finally conn.close()
  }

  def updateStatus(id: String, status: String): Unit = {
    val conn = connect()
    try {
      val ps = conn.prepareStatement(
        "UPDATE partitions SET status = ? WHERE id = ?"
      )
      ps.setString(1, status)
      ps.setObject(2, id)
      ps.executeUpdate()
    } finally conn.close()
  }

  def write(p: Partition): Unit = {
    val conn = connect()
    try {
      val ps = conn.prepareStatement(
        """INSERT INTO partitions (partition, type, status)
          |VALUES (?, ?, ?)
          |ON CONFLICT ON CONSTRAINT uq_partition_type
          |DO NOTHING
        """.stripMargin
      )
      ps.setString(1, p.partition)
      ps.setString(2, p.`type`)
      ps.setString(3, p.status)
      ps.executeUpdate()
    } finally conn.close()
  }
}