plugins { alias(libs.plugins.fabric.loom) }

val archivesBaseName = providers.gradleProperty("archives_base_name").get()
val mavenGroup = providers.gradleProperty("maven_group").get()

base {
    archivesName = archivesBaseName
    version = libs.versions.mod.version.get()
    group = mavenGroup
}

repositories {
    maven { url = uri("https://maven.meteordev.org/releases") }
    maven { url = uri("https://maven.meteordev.org/snapshots") }
    maven { url = uri("https://maven.fabricmc.net/") }
    mavenCentral()
}

dependencies {
    minecraft(libs.minecraft)
    implementation(libs.fabric.loader)
    modImplementation(libs.meteor.client)
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(25)) }
    withSourcesJar()
}

fun mcCompat(version: String): String {
    val stable = Regex("""^(\d{2})\.([1-9]\d*)(?:\.(\d+))?$""")
    val match = stable.matchEntire(version) ?: return version
    val (year, drop, _) = match.destructured
    return "~$year.$drop"
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version,
        "minecraft_version" to mcCompat(libs.versions.minecraft.get()),
        "jdk_version" to libs.versions.jdk.get()
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
}
