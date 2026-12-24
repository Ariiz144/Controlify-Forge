package dev.isxander.stonecutterconfigurator

import dev.kikugie.stonecutter.settings.StonecutterSettings
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.kotlin.dsl.*

class StonecutterConfiguratorPlugin : Plugin<Settings> {
    override fun apply(target: Settings) = with(target) {
        val ciSingleBuild = System.getenv("CI_SINGLE_BUILD")

        pluginManager.apply("dev.kikugie.stonecutter")
        pluginManager.withPlugin("dev.kikugie.stonecutter") {
            val registeredBuilds = parseBuilds(settingsDir.resolve("versions/builds.json"))
                .also { gradle.extra["registeredBuilds"] = it }

            extensions.configure<StonecutterSettings> {
                kotlinController = true
                centralScript = "build.gradle"

                create(rootProject) {
                    registeredBuilds.builds.forEach { (name, mcVersion, experimental) ->
                        if (ciSingleBuild != null && ciSingleBuild != name) return@forEach

                        version(name, mcVersion)
                    }
                    if (ciSingleBuild == null) {
                        vcsVersion = registeredBuilds.vcsVersion
                    }
                }
            }
        }
    }
}
