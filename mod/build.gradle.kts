plugins {
    kotlin("jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    // Kotlin
    implementation(kotlin("stdlib"))
    
    // JSON
    implementation("com.google.code.gson:gson:2.10.1")
    
    // HTTP Client
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
}

tasks.jar {
    archiveFileName.set("clientconnect-client-1.21.11-beta1.0.jar")
    manifest {
        attributes["Specification-Title"] = project.name
        attributes["Specification-Version"] = project.version
    }
}
