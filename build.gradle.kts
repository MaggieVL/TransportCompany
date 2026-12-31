plugins {
    id("java")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.hibernate.orm:hibernate-core:7.2.26.Final")
    implementation("com.mysql:mysql-connector-j:26.10.0")
    implementation("org.apache.logging.log4j:log4j-core:2.26.1")
    implementation("org.hibernate.validator:hibernate-validator:9.1.5.Final")
    annotationProcessor("org.hibernate.validator:hibernate-validator-annotation-processor:9.1.5.Final")
    implementation("org.glassfish.expressly:expressly:6.0.0")
    // Annotation processor for metamodel
    annotationProcessor("org.hibernate.orm:hibernate-processor:7.2.26.Final")
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("com.h2database:h2:2.5.252")
    testCompileOnly("org.projectlombok:lombok:1.18.38")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.38")
}

tasks.test {
    useJUnitPlatform()
}