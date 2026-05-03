@echo off
set "MAVEN_PROJECTBASEDIR=%~dp0"
set "MVNW_REPOURL=https://repo.maven.apache.org/maven2"

java -classpath "%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar" ^
     -Dhttps.proxyHost=127.0.0.1 ^
     -Dhttps.proxyPort=7890 ^
     org.apache.maven.wrapper.MavenWrapperMain %*
