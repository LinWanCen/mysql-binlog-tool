java -jar -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 ^
  -Xms2G -Xmx2G -Xmn500m ^
  -XX:+UseG1GC ^
  -XX:MaxGCPauseMillis=50 ^
  -XX:+OmitStackTraceInFastThrow ^
  -XX:+HeapDumpOnOutOfMemoryError ^
  -XX:+ExitOnOutOfMemoryError ^
  -XX:+PrintGCDetails ^
  -XX:+PrintGCDateStamps ^
  -XX:+UseGCLogFileRotation ^
  -XX:NumberOfGCLogFiles=5 ^
  -XX:GCLogFileSize=10M ^
  -Xloggc:app_gc_log ^
  -verbose:gc ^
  -Dfile.encoding=UTF-8 ^
  %* ^
  @project.build.finalName@.jar
pause