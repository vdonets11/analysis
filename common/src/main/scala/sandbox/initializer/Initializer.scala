package sandbox.initializer

import sandbox.dao.{FlywayMigrator, PartitionDAO}
import sandbox.metadata.partition.Partition
import sandbox.s3.BulkStorageClient

import java.nio.file.{Files, Paths}
import scala.jdk.CollectionConverters._

/**
 * Quick and dirty way to initialize data for tests and demos
 */
object Initializer {

  def main(args: Array[String]): Unit = {
    val testDataDir = args.headOption.getOrElse("/Users/admin/workspace/aegis/test_data")

    init(testDataDir, PartitionDAO.type_sentiment)
  }

  def init(path: String, partitionType: String): Unit = {
    FlywayMigrator.default()
    val s3  = BulkStorageClient.default
    val dao = PartitionDAO.default

    val files  = Files.list(Paths.get(path)).iterator().asScala.toSeq
    val byDate = files.groupBy { path =>
      val name = path.getFileName.toString
      name.take(10) // YYYY-MM-DD prefix
    }

    byDate.foreach { case (date, paths) =>
      paths.foreach { path =>
        Files.list(path).iterator().asScala.foreach(
          e => {
            val content  = new String(Files.readAllBytes(e))
            val filename = e.getFileName.toString
            s3.write(s"s3://sandbox/transcripts/$date/$filename", content)

          }
        )
      }

      dao.write(Partition(partition = date, `type` = partitionType, status = "available", id = "ignore_me"))
    }
  }
}
