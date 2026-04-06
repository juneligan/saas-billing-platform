plugins {
	java
	id("org.springframework.boot") version "4.0.3"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.saas.billing"
version = "0.0.1-SNAPSHOT"
description = "SaaS Billing Platform"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation(project(":shared-lib"))
	// Web
	implementation("org.springframework.boot:spring-boot-starter-web")

	// Data
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	runtimeOnly("org.postgresql:postgresql")

	// Schema migrations
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	implementation("org.flywaydb:flyway-database-postgresql")

	// Security
	implementation("org.springframework.boot:spring-boot-starter-security")

	// JWT — manually added, not on initializr
	implementation("io.jsonwebtoken:jjwt-api:0.12.6")
	runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
	runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")

	// Validation
	implementation("org.springframework.boot:spring-boot-starter-validation")

	// Observability
	implementation("org.springframework.boot:spring-boot-starter-actuator")

	// Dev
	developmentOnly("org.springframework.boot:spring-boot-devtools")

	// Test — this one starter covers everything (JUnit 5, Mockito, AssertJ)
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
