-- 下面是ignite创建表的sql

CREATE TABLE builder_aspect (
    id VARCHAR(50) PRIMARY KEY,
    code VARCHAR(50),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    owner VARCHAR(50),
    data VARCHAR(5000),
    ability VARCHAR(50)
) WITH "template=partitioned, backups=1, DATA_REGION=engine, affinity_key=id, cache_name=builder_aspect";


CREATE TABLE builder_relation (
        id VARCHAR(50) PRIMARY KEY,
        main_id VARCHAR(50),
        main_name VARCHAR(50),
        main_code VARCHAR(50),
        main_type VARCHAR(50),
        refer_id VARCHAR(50),
        refer_code VARCHAR(50),
        refer_name VARCHAR(50),
        refer_type VARCHAR(50),
        relation_type VARCHAR(50),
        msg VARCHAR(100),
        create_time TIMESTAMP,
        update_time TIMESTAMP
) WITH "template=partitioned, backups=1, DATA_REGION=engine, affinity_key=id, cache_name=builder_relation";


CREATE TABLE builder_twinning (
    id VARCHAR(50) PRIMARY KEY,
    code VARCHAR(50),
    parent_id VARCHAR(50),
    center VARCHAR(50),
    owner VARCHAR(10),
    version_id VARCHAR(50),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    name VARCHAR(255),
    data VARCHAR(5000),
) WITH "template=partitioned, backups=1, DATA_REGION=engine, affinity_key=id, cache_name=builder_twinning";


CREATE TABLE builder_twinning_version (
    id VARCHAR(50) PRIMARY KEY,
    tid VARCHAR(50),
    version VARCHAR(10),
    enabled TINYINT(1),
    data VARCHAR(5000),
    create_time TIMESTAMP,
    update_time TIMESTAMP
) WITH "template=partitioned, backups=1, DATA_REGION=engine, affinity_key=id, cache_name=builder_twinning_version";


CREATE TABLE digital_system_path (
    id BIGINT PRIMARY KEY,
    digital_system_code VARCHAR(255) NOT NULL,
    digital_system_path VARCHAR(255) NOT NULL,
    digital_system_connection_path VARCHAR(255) NOT NULL,
    delete_flag TINYINT(1) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL
) WITH "template=partitioned, backups=1, DATA_REGION=engine, affinity_key=id, cache_name=digital_system_path";


CREATE TABLE instance_twin (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    arrange_twin_id VARCHAR(64),
    ability_id VARCHAR(64),
    version VARCHAR(64),
    create_time DATETIME,
    update_time DATETIME,
    delete_flag VARCHAR(1) DEFAULT '1'
) WITH "template=partitioned, backups=1, DATA_REGION=engine, affinity_key=id, cache_name=instance_twin";

