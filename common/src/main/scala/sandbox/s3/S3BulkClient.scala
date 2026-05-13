package sandbox.s3

import sandbox.metadata.partition.Partition
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.{GetObjectRequest, ListObjectsV2Request, PutObjectRequest}

import java.net.URI
import java.nio.charset.StandardCharsets

/**
 * S3 implementation of bulk storage client
 *
 * @param s3     S3 client
 * @param bucket S3 bucket
 */
class S3BulkClient(
  private val s3:     S3Client,
  private val bucket: String
) extends BulkStorageClient {

  private def parse(url: String): (String, String) = {
    val uri = URI.create(url)
    require(uri.getScheme == "s3", s"Expected s3:// URL, got: $url")
    val bucket = uri.getHost
    val key    = uri.getPath.stripPrefix("/")
    (bucket, key)
  }

  def read(partition: Partition): Seq[String] = {
    val prefix  = s"transcripts/${partition.partition}/"
    val listReq = ListObjectsV2Request.builder().bucket(bucket).prefix(prefix).build()
    val keys    = s3.listObjectsV2Paginator(listReq)
                    .contents()
                    .iterator()
    val buf     = Seq.newBuilder[String]
    while (keys.hasNext) {
      val key    = keys.next().key()
      val getReq = GetObjectRequest.builder().bucket(bucket).key(key).build()
      buf += new String(s3.getObjectAsBytes(getReq).asByteArray(), StandardCharsets.UTF_8)
    }
    buf.result()
  }

  def read(url: String): String = {
    val (bucket, key) = parse(url)
    val req           = GetObjectRequest.builder().bucket(bucket).key(key).build()
    new String(s3.getObjectAsBytes(req).asByteArray(), StandardCharsets.UTF_8)
  }

  def writeResult(partition: Partition, content: String): Unit = {
    write(
      s"s3://${bucket}/results/${partition.partition}/output.json",
      content
    )
  }

  def write(url: String, content: String): Unit = {
    val (bucket, key) = parse(url)
    val bytes         = content.getBytes(StandardCharsets.UTF_8)
    val req           = PutObjectRequest.builder().bucket(bucket).key(key).build()
    s3.putObject(req, RequestBody.fromBytes(bytes))
  }
}