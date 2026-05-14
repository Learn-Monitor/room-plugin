plugins {
    java
}

repositories {
    mavenCentral()
    maven {
        name = "GitHubPackages"
        url = uri("https://maven.pkg.github.com/Learn-Monitor/student-database/")
        credentials {
            username = System.getenv("GITHUB_ACTOR")
            password = System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    compileOnly("igs-landstuhl:student-database:v1.1.0-SNAPSHOT-2") // TODO: Use an api only implementation here
    testImplementation("igs-landstuhl:student-database:v1.1.0-SNAPSHOT-2")

    // Only for local debugging:
    runtimeOnly("igs-landstuhl:student-database:v1.1.0-SNAPSHOT-2")

    // test framework (optional)
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

tasks.withType<Jar> {
    manifest {
        attributes["Implementation-Title"] = "Room Plugin"
        attributes["Implementation-Version"] = project.version
    }
}

// test configuration
tasks.test {
    useJUnitPlatform()
}

tasks.register<Copy>("deployPluginJar") {
    dependsOn(tasks.jar)

    from(tasks.jar)
    into(layout.buildDirectory.dir("debug-run/plugins"))
}
tasks.register<JavaExec>("runWithPlugin") {
    dependsOn("deployPluginJar")

    classpath = configurations.runtimeClasspath.get()

    mainClass.set("de.igslandstuhl.database.Application")

    workingDir = layout.buildDirectory.dir("debug-run").get().asFile

    standardInput = System.`in`
    systemProperty("jline.terminal", "jansi")
}
/*
tasks.withType<JavaExec> {
    jvmArgs("-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:5005")
}
*/

version = "v1.0.0"
group = "igs-landstuhl.plugins"