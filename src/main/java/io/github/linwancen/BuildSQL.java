package io.github.linwancen;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BuildSQL {

    private BuildSQL() {}

    public static void buildSQL(String binlogFile, Map<String, List<String>> columnMap) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(binlogFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(binlogFile + ".rollback.sql"))
        ) {
            String line;
            String opt = "";
            boolean old = true;
            String tableFullName = "";
            List<String> oldList = new ArrayList<>();
            List<String> newList = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("###   @")) {
                    String value = line.substring(line.lastIndexOf("=") + 1);
                    (old ? oldList : newList).add(value);
                } else if (line.startsWith("### WHERE")) {
                    old = true;
                } else if (line.startsWith("### SET")) {
                    old = false;
                } else if (line.startsWith("### DELETE FROM ")) {
                    WriteSQL.writeSQL(writer, opt, tableFullName, oldList, newList, columnMap);
                    tableFullName = line.substring(16);
                    opt = "DELETE";
                } else if (line.startsWith("### UPDATE ")) {
                    WriteSQL.writeSQL(writer, opt, tableFullName, oldList, newList, columnMap);
                    tableFullName = line.substring(11);
                    opt = "UPDATE";
                } else if (line.startsWith("### INSERT INTO ")) {
                    WriteSQL.writeSQL(writer, opt, tableFullName, oldList, newList, columnMap);
                    tableFullName = line.substring(16);
                    opt = "INSERT";
                } else if (line.startsWith("# at ")) {
                    WriteSQL.writeSQL(writer, opt, tableFullName, oldList, newList, columnMap);
                    tableFullName = "";
                    writer.write(line + "\n");
                }
            }
        }
    }
}
