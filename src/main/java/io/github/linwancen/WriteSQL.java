package io.github.linwancen;

import java.io.BufferedWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class WriteSQL {

    private WriteSQL() {}

    public static void writeSQL(BufferedWriter writer, String opt, String tableFullName,
                                List<String> oldList, List<String> newList, Map<String, List<String>> columnMap) throws IOException {
        List<String> columnList = columnMap.get(tableFullName);
        if (columnList == null) {
            return;
        }
        if (!oldList.isEmpty() && oldList.size() != columnList.size()) {
            notMatch(writer, tableFullName, " WHERE COLUMN SIZE NOT MATCH ", columnList, oldList);
        } else if (!newList.isEmpty() && newList.size() != columnList.size()) {
            notMatch(writer, tableFullName, " SET COLUMN SIZE NOT MATCH ", columnList, newList);
        } else if ("DELETE".equals(opt)) {
            ArrayList<String> list = new ArrayList<>();
            for (int i = 0; i < columnList.size(); i++) {
                String column = columnList.get(i);
                String value = oldList.get(i);
                list.add(escapeList(column, value));
            }
            writer.write("INSERT INTO " + tableFullName + " (`" + String.join("`,`", columnList) + "`)\n VALUES (" + String.join(",", list) + ");\n");
        } else if ("UPDATE".equals(opt)) {
            writer.write("UPDATE " + tableFullName + " SET\n");
            for (int i = 0; i < columnList.size() - 1; i++) {
                col(writer, oldList, columnList, i, ",\n");
            }
            col(writer, oldList, columnList, columnList.size() - 1, "\n");
            writer.write("WHERE\n");
            for (int i = 0; i < columnList.size() - 1; i++) {
                col(writer, newList, columnList, columnList.size() - 1, " AND\n");
            }
            col(writer, newList, columnList, columnList.size() - 1, ";\n");
        } else if ("INSERT".equals(opt)) {
            writer.write("DELETE FROM " + tableFullName + "WHERE\n");
            for (int i = 0; i < columnList.size() - 1; i++) {
                col(writer, newList, columnList, columnList.size() - 1, " AND\n");
            }
            col(writer, newList, columnList, columnList.size() - 1, ";\n");
        }
        oldList.clear();
        newList.clear();
    }

    public static void notMatch(BufferedWriter writer, String tableFullName, String tip,
                                List<String> columnList, List<String> valueList) throws IOException {
        writer.write("/*\n");
        writer.write(tableFullName + tip + columnList.size() + "!=" + valueList.size() + "\n");
        writer.write(String.join(",", columnList) + "\n");
        writer.write(String.join(",", valueList));
        writer.write("\n*/\n");
    }

    public static void col(BufferedWriter writer, List<String> valueList, List<String> columnList, int i, String end) throws IOException {
        String k = columnList.get(i);
        String v = valueList.get(i);
        writer.write("`" + k + "`=" + v + end);
    }

    public static final Pattern NUM_PATTERN = Pattern.compile("^\\d++$");

    public static String escapeList(String name, String value) {
        if (value.endsWith(")")) {
            int i = value.indexOf(" (");
            if (i > 0) {
                return value.substring(0, i);
            }
        }
        if (name.contains("date") || name.contains("time")) {
            try {
                if (!NUM_PATTERN.matcher(value).find()) {
                    return value;
                }
                long time = Long.parseLong(value);
                if (value.length() == 10) {
                    time *= 1000;
                }
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
                return "'" + sdf.format(time) + "'";
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        return value;
    }
}
