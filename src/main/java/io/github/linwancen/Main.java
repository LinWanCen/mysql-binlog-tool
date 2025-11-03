package io.github.linwancen;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        String url = System.getProperty("url");
        String c = System.getProperty("c", "com.mysql.cj.jdbc.Driver");
        String u = System.getProperty("u");
        String p = System.getProperty("p");
        String binlogFile = System.getProperty("f");
        Scanner scanner = new Scanner(System.in);
        if (binlogFile == null) {
            System.out.println("\n\n# Find files that are larger than the time of the event\n" +
                    "ll -rth\n" +
                    "\n" +
                    "# Find start position and end position use:\n" +
                    "mysqlbinlog --base64-output=DECODE-ROWS mysql-bin.000001 -v | less\n" +
                    "/someThing Enter\n" +
                    "/BEGIN Enter Shift+N\n" +
                    "ESC\n" +
                    ":q\n" +
                    "\n" +
                    "# Export file like\n" +
                    "mysqlbinlog --base64-output=DECODE-ROWS mysql-bin.000001 -v --start-position= --# end-position= > /tmp/2025-10-30.sql\n" +
                    "\n" +
                    "# export rollback sql\n" +
                    "java -jar mysql-binlog-tool.jar -Durl=jdbc:mysql://localhost:3306/ -Du=root -Dp=root -Df=/tmp/2025-10-30.sql\n\n");

            System.out.println("\nPlease input binlog file: ");
            binlogFile = scanner.nextLine();
        }
        if (url == null) {
            System.out.println("\nPlease input db url: like jdbc:mysql://localhost:3306");
            url = scanner.nextLine();
        }
        if (u == null) {
            System.out.println("\nPlease input db user: ");
            u = scanner.nextLine();
        }
        if (p == null) {
            System.out.println("\nPlease input db pass: ");
            p = scanner.nextLine();
        }
        Map<String, List<String>> columnMap = LoadColumnMap.loadColumnMap(c, url, u, p);
        BuildSQL.buildSQL(binlogFile, columnMap);
    }
}