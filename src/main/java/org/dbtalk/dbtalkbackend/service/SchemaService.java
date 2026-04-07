package org.dbtalk.dbtalkbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.dbtalk.dbtalkbackend.entity.*;
import org.dbtalk.dbtalkbackend.repository.*;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SchemaService {
    private final UserDatabaseRepository userDatabaseRepository;
    private final DbTableRepository dbTableRepository;
    private final DbColumnRepository dbColumnRepository;
    private final DbRelationshipRepository dbRelationshipRepository;
    private Connection createConnection(UserDatabase db) throws Exception {

        String url = "jdbc:mysql://" + db.getHost() + ":" + db.getPort() + "/" + db.getDbName();

        return DriverManager.getConnection(
                url,
                db.getUsername(),
                db.getPassword()
        );
    }
    public void extractAndStoreSchema(Long dbId) {

        UserDatabase db = userDatabaseRepository.findById(dbId)
                .orElseThrow(() -> new RuntimeException("DB not found"));

        try (Connection conn = createConnection(db)) {

            // clear old data
            dbRelationshipRepository.deleteByDatabaseId(dbId);
            dbColumnRepository.deleteByDatabaseId(dbId);
            dbTableRepository.deleteByDatabaseId(dbId);

            extractTables(conn, db);
            extractColumns(conn, db);
            extractRelationships(conn, db);

        } catch (Exception e) {
            throw new RuntimeException("Schema extraction failed: " + e.getMessage());
        }
    }
    private void extractTables(Connection conn, UserDatabase db) throws Exception {

        String sql = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ?";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, db.getDbName());

        ResultSet rs = ps.executeQuery();

        List<DbTable> tables = new ArrayList<>();

        while (rs.next()) {
            DbTable table = new DbTable();
            table.setTableName(rs.getString("TABLE_NAME"));
            table.setDatabase(db);
            tables.add(table);
        }

        dbTableRepository.saveAll(tables);
    }
    private void extractColumns(Connection conn, UserDatabase db) throws Exception {

        String sql = "SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ?";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, db.getDbName());

        ResultSet rs = ps.executeQuery();

        Map<String, DbTable> tableMap = dbTableRepository.findByDatabase(db)
                .stream()
                .collect(Collectors.toMap(DbTable::getTableName, t -> t));

        List<DbColumn> columns = new ArrayList<>();

        while (rs.next()) {
            DbColumn col = new DbColumn();
            col.setColumnName(rs.getString("COLUMN_NAME"));
            col.setDataType(rs.getString("DATA_TYPE"));
            col.setTable(tableMap.get(rs.getString("TABLE_NAME")));

            columns.add(col);
        }

        dbColumnRepository.saveAll(columns);
    }
    private void extractRelationships(Connection conn, UserDatabase db) throws Exception {

        String sql = """
        SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME
        FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
        WHERE TABLE_SCHEMA = ?
        AND REFERENCED_TABLE_NAME IS NOT NULL
    """;

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, db.getDbName());

        ResultSet rs = ps.executeQuery();

        List<DbRelationship> relations = new ArrayList<>();

        while (rs.next()) {

            DbRelationship rel = new DbRelationship();
            rel.setTableName(rs.getString("TABLE_NAME"));
            rel.setColumnName(rs.getString("COLUMN_NAME"));
            rel.setReferencedTableName(rs.getString("REFERENCED_TABLE_NAME"));
            rel.setReferencedColumnName(rs.getString("REFERENCED_COLUMN_NAME"));
            rel.setDatabase(db);

            relations.add(rel);
        }

        dbRelationshipRepository.saveAll(relations);
    }
}