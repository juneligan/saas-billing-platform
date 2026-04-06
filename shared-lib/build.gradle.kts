plugins {
    java
    id("io.spring.dependency-management")
}

//dependencies {
//    // Web — for @RestControllerAdvice, HttpServletRequest
//    implementation("org.springframework.boot:spring-boot-starter-web")
//
//    // Security — for JwtAuthFilter base
//    implementation("org.springframework.boot:spring-boot-starter-security")
//
//    // JWT
//    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
//    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
//    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")
//
//    // Validation — for exception handler MethodArgumentNotValidException
//    implementation("org.springframework.boot:spring-boot-starter-validation")
//
//    // Jackson
//    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
//
//}
dependencies {
    // Spring core — no web server, no servlet
    implementation("org.springframework.boot:spring-boot-starter")

    // spring-web for @RestControllerAdvice, ResponseEntity, @ExceptionHandler
    implementation("org.springframework:spring-web:7.0.5")

    // Security
    implementation("org.springframework.security:spring-security-core")
    implementation("org.springframework.security:spring-security-config")
    implementation("org.springframework.security:spring-security-web")

    // Servlet API — compileOnly so JwtAuthFilter/BaseSecurityConfig compile
    // but the API never leaks to WebFlux consumers (api-gateway)
    compileOnly("jakarta.servlet:jakarta.servlet-api")

    // Jackson 3 — tools.jackson.databind.ObjectMapper (used in BaseSecurityConfig)
    implementation("tools.jackson.core:jackson-databind")

    // Jackson 2 annotations — com.fasterxml.jackson.annotation.* (used in ErrorResponse)
    // Per your project rules: annotations still use com.fasterxml namespace
    implementation("com.fasterxml.jackson.core:jackson-annotations")

    // JWT
    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")

    // Validation
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
}

tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf(
        "--add-opens", "java.base/java.lang=ALL-UNNAMED",
        "-Xlint:-module"   // suppress module warnings
    ))
}