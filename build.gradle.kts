plugins {
    java
}

sourceSets.main {
    java.setSrcDirs(listOf("src"))
}

val mindustryVersion = "latest"
val projectName = project.name

repositories {
    mavenCentral()
    ivy {
        url = uri("https://github.com/")
        patternLayout {
            artifact("/[organisation]/[module]/releases/[revision]/download/dependencies.jar")
            artifact("/[organisation]/[module]/releases/[revision]/download/dependencies(-[classifier]).jar")
        }
        metadataSources { artifact() }
        content { includeVersion("Anuken", "Mindustry", mindustryVersion) }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    compileOnly("Anuken:Mindustry:$mindustryVersion")
}

tasks.jar {
    archiveFileName.set("${projectName}Desktop.jar")
    from(configurations.runtimeClasspath.map { files ->
        files.map { if (it.isDirectory) it else zipTree(it) }
    })
    from(projectDir) { include("mod.hjson", "icon.png") }
    from("assets/") { include("**") }
}
