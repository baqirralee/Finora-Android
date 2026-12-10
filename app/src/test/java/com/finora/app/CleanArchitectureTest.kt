package com.finora.app

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import com.lemonappdev.konsist.api.ext.list.properties
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

class CleanArchitectureTest {

    @Test
    fun cleanArchitecture_layers_respectDependencyRule() {
        Konsist.scopeFromProduction()
            .assertArchitecture {
                val domain = Layer("Domain", "com.finora.app.domain..")
                val data = Layer("Data", "com.finora.app.data..")
                val presentation = Layer("Presentation", "com.finora.app.presentation..")

                domain.dependsOnNothing()
                data.dependsOn(domain)
                presentation.dependsOn(domain)
            }
    }

    @Test
    fun presentationLayer_imports_neverTouchNetworkOrTinkStorage() {
        val forbiddenPrefixes = listOf(
            "retrofit2.",
            "okhttp3.",
            "androidx.datastore.",
            "com.google.crypto.tink.",
            "com.finora.app.data.remote.",
            "com.finora.app.data.local.",
        )

        Konsist.scopeFromProduction()
            .files
            .withPackage("com.finora.app.presentation..")
            .assertFalse { file ->
                file.imports.any { imp ->
                    forbiddenPrefixes.any { prefix -> imp.name.startsWith(prefix) }
                }
            }
    }

    @Test
    fun domainModels_properties_neverUseDoubleForMoney() {
        Konsist.scopeFromProduction()
            .classes()
            .withPackage("com.finora.app.domain.model..")
            .properties()
            .assertFalse { prop ->
                prop.type?.name == "Double"
            }
    }
}
