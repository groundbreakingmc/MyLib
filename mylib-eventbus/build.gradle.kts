plugins {
    id("mylib.module")
}

description = "The event bus of MyLib, without Bukkit"

dependencies {
    compileOnly(libs.jetbrains.annotations)

    // Testing
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}
