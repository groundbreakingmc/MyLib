plugins {
    id("mylib.module")
}

description = "The SQL database layer of MyLib, without Bukkit"

dependencies {
    // Not bundled: the plugin that uses MyLib provides it, for example through plugin.yml libraries.
    compileOnly(libs.hikaricp)
    // Only DatabaseSettings reads a config, and its caller has mylib-config.
    compileOnly(project(":mylib-config"))

    // Annotations
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    compileOnly(libs.jetbrains.annotations)

    // Testing
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testRuntimeOnly(libs.sqlite.jdbc)
}
