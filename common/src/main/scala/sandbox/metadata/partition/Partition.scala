package sandbox.metadata.partition

/**
 * A partition record
 *
 * @param id        unique id
 * @param partition name of the partition, date in our case
 * @param `type`    analyzer type associated with this partition
 * @param status    one of "available", "working", "complete"
 */
case class Partition(
  id:        String,
  partition: String,
  `type`:    String,
  status:    String
)
