CREATE TABLE partitions (
    id        TEXT        NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    partition TEXT        NOT NULL,
    type      TEXT        NOT NULL,
    status    TEXT        NOT NULL,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW())::BIGINT,
    CONSTRAINT uq_partition_type UNIQUE (partition, type)
);
