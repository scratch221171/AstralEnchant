import net.scratch221171.mdk.build.req
import net.scratch221171.mdk.build.platformArtifacts

plugins {
    id("neoforge-mod-conventions")
    id("neoforge-config-conventions")
    id("com.diffplug.spotless") version "8.7.0"
}

val curiosVersion: String by project
val modonomiconVersion: String by project
val clumpsVersion: String by project
val appleskinVersion: String by project

// Mod Dependencies
dependencies {
    compileOnly(libs.curios) {
        version { require(curiosVersion) }
        artifact { classifier = "api" }
    }
    implementation(libs.curios, req(curiosVersion))
    ciRuntimeMods(libs.curios, req(curiosVersion))

    implementation(libs.modonomicon.mc2612.neoforge, req(modonomiconVersion))
    ciRuntimeMods(libs.modonomicon.mc2612.neoforge, req(modonomiconVersion))

    implementation(libs.clumps, req(clumpsVersion))
    ciRuntimeMods(libs.clumps, req(clumpsVersion))

    implementation(libs.appleskin, req(appleskinVersion))
    ciRuntimeMods(libs.appleskin, req(appleskinVersion))
}

platformArtifacts {
    publishingDependencies {
        required("modonomicon")
        optional("enchantment-descriptions")
        optional("curios")
        optional("clumps")
        optional("appleskin")
    }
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
