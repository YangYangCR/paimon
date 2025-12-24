package com.data;

import org.apache.paimon.catalog.*;
import org.apache.paimon.data.BinaryString;
import org.apache.paimon.fs.Path;
import org.apache.paimon.fs.local.LocalFileIO;
import org.apache.paimon.options.Options;
import org.apache.paimon.schema.Schema;
import org.apache.paimon.types.DataTypes;
import org.apache.paimon.table.Table;
import org.apache.paimon.table.sink.BatchTableCommit;
import org.apache.paimon.table.sink.BatchWriteBuilder;
import org.apache.paimon.table.sink.BatchTableWrite;
import org.apache.paimon.table.source.ReadBuilder;
import org.apache.paimon.table.source.TableScan;
import org.apache.paimon.data.GenericRow;

import java.util.HashMap;

public class PaimonDemo {

    public static void main(String[] args) throws Exception {

        // 1️⃣ Catalog 目录（本地路径即可）
        Options options = new Options();
        options.set("warehouse", "file:///tmp/paimon-warehouse");
//        options.set("bucket", "4");
        options.set("bucket", "1");  // 单 bucket
        options.set("primary-key", ""); // 不要主键

        Catalog catalog = CatalogFactory.createCatalog(CatalogContext.create(options));

        String database = "demo_db";
        Identifier identifier = Identifier.create(database, "users");

        // 2️⃣ 创建 DB
        if (!catalog.databaseExists(database)) {
            catalog.createDatabase(database, false);
        }

        // 3️⃣ 定义表 Schema
        Schema schema = Schema.newBuilder()
                .column("id", DataTypes.INT())
                .column("name", DataTypes.STRING())
                .column("age", DataTypes.INT())
                .primaryKey("id")
                .options(new HashMap<>())
                .build();

        // 4️⃣ 创建表（不存在才建）
        if (!catalog.tableExists(identifier)) {
            catalog.createTable(identifier, schema, false);
        }

        Table table = catalog.getTable(identifier);

        // 5️⃣ 写数据
//        BatchWriteBuilder writeBuilder = table.newBatchWriteBuilder();
//        BatchTableWrite write = writeBuilder.newWrite();
//        BatchTableCommit commit = writeBuilder.newCommit();
//
//        write.write(GenericRow.of(1, BinaryString.fromString("Tom"), 18), 1);
//        write.write(GenericRow.of(2, BinaryString.fromString("Jerry"), 20), 2);
//
//        commit.commit(write.prepareCommit());
//        write.close();
//        commit.close();

        // 6️⃣ 查询数据
        ReadBuilder readBuilder = table.newReadBuilder();
        TableScan scan = readBuilder.newScan();
        TableScan.Plan plan = scan.plan();

        readBuilder.newRead().createReader(plan).forEachRemaining(row -> {
                    System.out.println(row.toString());
                    System.out.println(row.getString(1));
                }

        );
    }
}
