import net.scratch221171.mdk.build.req

plugins {
    id("lexforge-legacy-common-conventions")
    id("lexforge-legacy-common-config-conventions")
    id("com.diffplug.spotless") version "8.7.0"
}

val modonomiconVersion: String by project

dependencies {
    modCompileOnly(libs.modonomicon.mc1201.common, req(modonomiconVersion))
}

spotless {
    java {
        target("src/main/**/*.java")
        palantirJavaFormat()

        formatAnnotations()
        importOrder()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}
