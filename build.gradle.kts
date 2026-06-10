plugins {
    java
}

group = "org.mundo.core"
version = "1.0"

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.1.2.build.+")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly(files("libs/diaPlugin-1.0.jar"))
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(26))
    }
}