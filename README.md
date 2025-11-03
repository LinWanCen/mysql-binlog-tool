# MySQL binlog tool

Generate rollback SQL from db and binlog export file with Java 8.

```shell


# Find files that are larger than the time of the event
ll -rth

# Find start position and end position use:
mysqlbinlog --base64-output=DECODE-ROWS mysql-bin.000001 -v | less
/someThing Enter
/BEGIN Enter Shift+N
ESC
:q

# Export file like
mysqlbinlog --base64-output=DECODE-ROWS mysql-bin.000001 -v --start-position= --# end-position= > /tmp/2025-10-30.sql

# export rollback sql
java -jar mysql-binlog-tool.jar -Durl=jdbc:mysql://localhost:3306/ -Du=root -Dp=root -Df=/tmp/2025-10-30.sql


```