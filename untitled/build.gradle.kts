plugins {
    id("java")
}

group = "org.jetbrains.plugins.template"
version = "2.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("chat.giga:langchain4j-gigachat:0.1.8")
}

tasks.test {
    useJUnitPlatform()
}