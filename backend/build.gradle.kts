plugins {
    jacoco
    alias(libs.plugins.org.springframework.boot)
    alias(libs.plugins.io.spring.dependency.management)
}

dependencies {
    implementation(projects.common)
    implementation(projects.rabbitmq)
    implementation(projects.flyway)

    developmentOnly(libs.spring.boot.devtools)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.aop)

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.data.redis)
    implementation(libs.spring.session.data.redis)
    implementation(libs.spring.boot.starter.data.mongodb)
    implementation(libs.spring.boot.starter.data.mongodb.reactive)
    implementation(libs.spring.boot.starter.webflux) // GitHub API Client
    implementation(libs.springdoc.openapi.starter.webmvc.ui)
    implementation(libs.spring.boot.starter.batch)
    implementation(libs.spring.boot.starter.amqp)
    implementation(libs.postgresql)

    implementation(libs.jjwt.api)
    implementation(libs.spring.boot.starter.security)

    implementation(libs.spring.boot.starter.oauth2.client)

    implementation(libs.spring.boot.starter.thymeleaf)
    implementation(libs.thymeleaf.extras.springsecurity6)

    implementation(libs.awssdk.ses)
    implementation(libs.awssdk.s3)
    implementation(libs.awssdk.athena)

    implementation(libs.jsoup)  // HTML 파싱용

    implementation(libs.hwpxlib) // 이력서 hwpx(한글) 출력용

    implementation(libs.logback.slack.appender)
    implementation(libs.logstash.logback.encoder)

    implementation(libs.rsql.jpa.spring.boot.starter)

    implementation(libs.flyway.database.postgresql)

    runtimeOnly(libs.jjwt.impl)
    runtimeOnly(libs.jjwt.jackson)

    runtimeOnly(libs.postgresql)
    // H2 는 테스트(application-test.yml)에서만 쓴다. 운영 클래스패스에 두지 않는다 (12월 API 보안 권고 대응).
    testRuntimeOnly(libs.h2database)

    compileOnly(libs.lombok)

    annotationProcessor(libs.lombok)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.security.test)
    testImplementation(libs.reactor.test)
    // Flyway 마이그레이션을 실제 PostgreSQL 에서 검증 (H2 는 부분 인덱스 등 PG 문법 미지원)
    testImplementation(libs.embedded.postgres)
    testImplementation(platform(libs.embedded.postgres.binaries.bom))
    testRuntimeOnly(libs.embedded.postgres.binaries.darwin.arm64)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks {
    bootJar { enabled = true }
    jar { enabled = true }
}

tasks.clean {
    delete(file("src/main/generated"))
}

tasks.withType<Test> {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

jacoco {
    toolVersion = "0.8.12"
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco"))
    }
    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it) {
                exclude(
                    // DTOs and Requests/Responses
                    "**/dto/**",
                    "**/request/**",
                    "**/response/**",
                    // Entities and Models (simple data classes)
                    "**/model/**",
                    "**/document/**",
                    // Configuration classes
                    "**/config/**",
                    "**/global/config/**",
                    // Deprecated code
                    "**/deprecated/**",
                    // API interfaces (Swagger)
                    "**/api/**",
                    // Controllers (tested via integration tests)
                    "**/controller/**",
                    // Event classes
                    "**/event/**",
                    "**/eventlistener/**",
                    // Exceptions
                    "**/exception/**",
                    // Initializers and batch jobs
                    "**/initializer/**",
                    "**/batch/**",
                    // Infrastructure (external API clients)
                    "**/infra/**",
                    "**/client/**",
                    // Application entry point
                    "**/KospApplication*"
                )
            }
        })
    )
}

tasks.jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit {
                minimum = "0.90".toBigDecimal()
            }
        }
    }
    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it) {
                exclude(
                    "**/dto/**",
                    "**/request/**",
                    "**/response/**",
                    "**/model/**",
                    "**/document/**",
                    "**/config/**",
                    "**/global/config/**",
                    "**/deprecated/**",
                    "**/api/**",
                    "**/controller/**",
                    "**/event/**",
                    "**/eventlistener/**",
                    "**/exception/**",
                    "**/initializer/**",
                    "**/batch/**",
                    "**/infra/**",
                    "**/client/**",
                    "**/KospApplication*"
                )
            }
        })
    )
}
