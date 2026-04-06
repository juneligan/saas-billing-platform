plugins {
    java
    id("org.springframework.boot") version "4.0.3"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.saas.billing"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
    // Force-exclude servlet API from every dependency transitively
    all {
        // Prevent servlet stack from leaking in transitively from shared-lib
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-web")
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-tomcat")
        exclude(group = "org.springframework", module = "spring-webmvc")
        exclude(group = "jakarta.servlet", module = "jakarta.servlet-api")
        // Possibly also needed:
        exclude(group = "org.springframework", module = "spring-webmvc")
    }
}

repositories {
    mavenCentral()
}

extra["springCloudVersion"] = "2025.1.1"

dependencies {
    implementation("org.springframework.cloud:spring-cloud-starter-gateway-server-webflux")
    implementation("org.springframework.boot:spring-boot-starter-data-redis-reactive")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    implementation(project(":shared-lib"))
//    implementation(project(":shared-lib")) {
//        // Exclude the 'web' starter specifically from this project
//        exclude(group = "org.springframework.boot", module = "spring-boot-starter-web")
//    }
    // 2. Ensure the Jakarta Servlet API is present for the classpath scanner
    // Use 'compileOnly' if you want to ensure it's not used for coding,
    // but 'runtimeOnly' or 'implementation' is safer for Boot 4.0 stability.
    runtimeOnly("jakarta.servlet:jakarta.servlet-api")

    // Add WebFlux security explicitly for the gateway
    implementation("org.springframework.boot:spring-boot-starter-security")  // brings in webflux variant since web is excluded


    // Netty native DNS resolver for MacOS M2 (Apple Silicon)
    runtimeOnly("io.netty:netty-resolver-dns-native-macos:4.2.10.Final:osx-aarch_64")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
    }
}
tasks.withType<org.springframework.boot.gradle.tasks.run.BootRun> {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
tasks.withType<Test> {
    useJUnitPlatform()
}