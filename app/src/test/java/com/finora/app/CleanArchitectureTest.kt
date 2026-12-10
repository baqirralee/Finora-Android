package com.finora.app

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import org.junit.Test

class CleanArchitectureTest {

    @Test
    fun cleanArchitecture_layers_respectDependencyRule() {
        Konsist.scopeFromProject()
            .assertArchitecture {
                val domain = Layer("Domain", "com.finora.app.domain..")
                val data = Layer("Data", "com.finora.app.data..")
                val presentation = Layer("Presentation", "com.finora.app.presentation..")

                domain.dependsOnNothing()
                data.dependsOn(domain)
                presentation.dependsOn(domain)
            }
    }
}
