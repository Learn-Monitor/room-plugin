./gradlew deployPluginJar

DEPS=$(./gradlew -q printRuntimeClasspath)

PLUGIN_JAR=$(find build/libs -name "*.jar" | head -n 1)

cat > .vscode/launch.json <<EOF
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "request": "launch",
            "name": "Run test server",
            "mainClass": "de.igslandstuhl.database.Application",
            "classPaths": ["$DEPS", "$PLUGIN_JAR"]
        }
    ]
}
EOF