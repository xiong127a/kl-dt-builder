-- 下面是ignite创建表的sql

CREATE TABLE BUILDER.builder_aspect (
    id VARCHAR(50) PRIMARY KEY,
    code VARCHAR(50),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    owner VARCHAR(50),
    data VARCHAR(60000),
    ability VARCHAR(50)
) WITH "template=replicated, backups=2, DATA_REGION=engine, affinity_key=id, cache_name=builder_aspect";


CREATE TABLE BUILDER.builder_relation (
        id VARCHAR(50) PRIMARY KEY,
        main_id VARCHAR(50),
        main_code VARCHAR(50),
        main_type VARCHAR(50),
        refer_id VARCHAR(50),
        refer_code VARCHAR(50),
        refer_type VARCHAR(50),
        relation_type VARCHAR(50),
        msg VARCHAR(200),
        create_time TIMESTAMP,
        update_time TIMESTAMP
) WITH "template=replicated, backups=2, DATA_REGION=engine, affinity_key=id, cache_name=builder_relation";


CREATE TABLE BUILDER.builder_twinning (
    id VARCHAR(50) PRIMARY KEY,
    code VARCHAR(50),
    parent_id VARCHAR(50),
    center VARCHAR(50),
    owner VARCHAR(20),
    version_id VARCHAR(50),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    data VARCHAR(60000),
) WITH "template=replicated, backups=2, DATA_REGION=engine, affinity_key=id, cache_name=builder_twinning";


CREATE TABLE BUILDER.builder_twinning_version (
    id VARCHAR(50) PRIMARY KEY,
    tid VARCHAR(50),
    version VARCHAR(10),
    enabled TINYINT(1),
    data VARCHAR(60000),
    create_time TIMESTAMP,
    update_time TIMESTAMP
) WITH "template=replicated, backups=2, DATA_REGION=engine, affinity_key=id, cache_name=builder_twinning_version";


CREATE TABLE BUILDER.digital_system_path (
    id BIGINT PRIMARY KEY,
    digital_system_code VARCHAR(255) NOT NULL,
    digital_system_path VARCHAR(255) NOT NULL,
    digital_system_connection_path VARCHAR(255) NOT NULL,
    delete_flag TINYINT(1) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL
) WITH "template=replicated, backups=2, DATA_REGION=engine, affinity_key=id, cache_name=digital_system_path";


CREATE TABLE BUILDER.instance_twin (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    arrange_twin_id VARCHAR(64),
    ability_id VARCHAR(64),
    version VARCHAR(64),
    create_time DATETIME,
    update_time DATETIME,
    delete_flag VARCHAR(1) DEFAULT '1'
) WITH "template=replicated, backups=2, DATA_REGION=engine, affinity_key=id, cache_name=instance_twin";


CREATE TABLE BUILDER.builder_data_schema (
    id VARCHAR(50) PRIMARY KEY,
    code VARCHAR(50),
    name VARCHAR(50),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    data VARCHAR(60000),
) WITH "template=replicated, backups=2, DATA_REGION=engine, affinity_key=id, cache_name=builder_data_schema";
