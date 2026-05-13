package sandbox.s3

import sandbox.metadata.partition.Partition
import software.amazon.awssdk.auth.credentials.{AwsBasicCredentials, StaticCredentialsProvider}
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.model.CreateBucketRequest
import software.amazon.awssdk.services.s3.{S3Client, S3Configuration}

import java.net.URI

/**
 * Stores raw transcripts and analysis outputs
 */
trait BulkStorageClient {

  /**
   * Reads inputs for given partition
   *
   * @param partition we want to analyze
   * @return
   */
  def read(partition: Partition): Seq[String]

  /**
   * Writes outputs of analysis for given partition
   *
   * @param partition that was analyzed
   * @param content   raw text result
   */
  def writeResult(partition: Partition, content: String): Unit

  /**
   * Writes given data to given URL
   *
   * @param url     where to store content
   * @param content raw content to store
   */
  def write(url: String, content: String): Unit

  /**
   * Reads text data at given URL
   *
   * @param url to read from
   * @return
   */
  def read(url: String): String
}

object BulkStorageClient {

  /**
   * Convenience method for getting a default instance
   */
  lazy val default: BulkStorageClient = {
    val bucketName = "sandbox"
    val s3         = S3Client.builder()
                             .region(Region.of("us-east-1"))
                             .endpointOverride(URI.create("http://localhost:4566/"))
                             .serviceConfiguration(
                               S3Configuration.builder()
                                              .pathStyleAccessEnabled(true)
                                              .build()
                             )
                             .credentialsProvider(
                               StaticCredentialsProvider.create(
                                 AwsBasicCredentials.create("test", "test")
                               )
                             )
                             .build()
    s3.createBucket(
      CreateBucketRequest.builder()
                         .bucket(bucketName)
                         .build()
    )
    new S3BulkClient(
      s3,
      bucketName
    )
  }
}