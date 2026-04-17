plugins {
    id("java")
}

group = "org.s21"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc:4.1.0-M2")
    implementation("org.springframework.boot:spring-boot-starter-webflux:4.1.0-M2")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa:4.1.0-M2")
    implementation("org.springframework.boot:spring-boot-starter-security:4.1.0-M2")
    implementation("org.postgresql:postgresql:42.7.10")
    implementation("org.eclipse:yasson:3.0.4")
    implementation("io.jsonwebtoken:jjwt-api:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.13.0")
}

tasks.test {
    useJUnitPlatform()
}