package io.github.linwancen;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LoadColumnMap {

    private LoadColumnMap() {}

    public static Map<String, List<String>> loadColumnMap(String c, String url, String u, String p) throws ClassNotFoundException, SQLException {
        LinkedHashMap<String, List<String>> columnMap = new LinkedHashMap<>();
        Class.forName(c);
        String sql = "select table_schema,table_name,ordinal_position,column_name " +
                "from information_schema.`columns` order by " +
                "table_schema,table_name,ordinal_position,column_name";
        try (Connection connection = DriverManager.getConnection(url, u, p);
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)
        ) {
            while (rs.next()) {
                String tableSchema = rs.getString("table_schema");
                String tableName = rs.getString("table_name");
                String columnName = rs.getString("column_name");
                columnMap.computeIfAbsent("`" + tableSchema + "`.`" + tableName + "`", k -> new ArrayList<>()).add(columnName);
            }
        }
        return columnMap;
    }
}
