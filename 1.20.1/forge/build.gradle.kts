import net.scratch221171.mdk.build.req
import net.scratch221171.mdk.build.platformArtifacts

plugins {
    id("lexforge-legacy-mod-conventions")
    id("lexforge-legacy-config-conventions")
    id("com.diffplug.spotless") version "8.7.0"
}

val mixinextrasVersion: String by project

val ae2Version: String by project
val guidemeVersion: String by project
val mekanismVersion: String by project
val createVersion: String by project

val curiosVersion: String by project
val modonomiconVersion: String by project
val modonomiconModrinthVersion: String by project
val clumpsVersion: String by project
val appleskinVersion: String by project

// Mod Dependencies
dependencies {
    // Forge 1.20.1にはMixinExtrasが入っていないので同梱する
    compileOnly("io.github.llamalad7:mixinextras-common:$mixinextrasVersion")
    annotationProcessor("io.github.llamalad7:mixinextras-common:$mixinextrasVersion")
    implementation("io.github.llamalad7:mixinextras-forge:$mixinextrasVersion")
    jarJar("io.github.llamalad7:mixinextras-forge:$mixinextrasVersion")

    modImplementation(libs.ae2, req(ae2Version))
    ciRuntimeMods(libs.ae2, req(ae2Version))

    // AE2の前提mod
    modImplementation(libs.guideme, req(guidemeVersion))
    ciRuntimeMods(libs.guideme, req(guidemeVersion))

    modImplementation(libs.mekanism, req(mekanismVersion))
    ciRuntimeMods(libs.mekanism, req(mekanismVersion))

    modImplementation(libs.create, req(createVersion))
    ciRuntimeMods(libs.create, req(createVersion))

    modImplementation(libs.curios.forge, req(curiosVersion))
    ciRuntimeMods(libs.curios.forge, req(curiosVersion))

    modImplementation(libs.modonomicon.mc1201.forge, req(modonomiconVersion))
    // Mavenのjarは開発環境用の名前のままで、本番のForgeでは起動できない。CIの起動試験にはModrinthの配布版を使う
    ciRuntimeMods(libs.modonomicon.modrinth, req(modonomiconModrinthVersion))

    modImplementation(libs.clumps, req(clumpsVersion))
    ciRuntimeMods(libs.clumps, req(clumpsVersion))

    modImplementation(libs.appleskin.forge, req(appleskinVersion))
    ciRuntimeMods(libs.appleskin.forge, req(appleskinVersion))
}

// 他modのクラスへのmixin。相手のmodの更新で合わなくなっても、起動できなくならないように分けている
val modId = property("modId").toString()
mixin {
    config("$modId.compat.mixins.json")
}
tasks.jar {
    manifest.attributes(mapOf("MixinConfigs" to "$modId.mixins.json,$modId.compat.mixins.json"))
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
