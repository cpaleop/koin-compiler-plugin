// RUN_PIPELINE_TILL: BACKEND
// Regression for https://github.com/InsertKoinIO/koin-compiler-plugin/issues/85 (real-world shape).
//
// Unlike cross_module_dsl_provider_missing_d001.kt (untyped `startKoin { modules(appModule) }`,
// which already ran the cross-module DSL requirement check via Phase 3.1's DSL-only A3 pass), this
// topology mixes a TYPED `startKoin<MyApp>()` / `@KoinApplication` entry with a DSL module loaded
// directly in the trailing lambda: `startKoin<MyApp> { modules(FeatureUiModule.providers) }`.
//
// Before the fix: A3 (CompileSafetyValidator.validateFullGraph) only ever received `dslDefinitions`
// collected from THIS (app) compile's own Phase 2 walk — empty here, since app writes no DSL calls
// of its own. `feature.FeatureUiModule.providers`'s `HomeViewModel` definition was collected during
// FEATURE's own Phase 2, in feature's own compile, and never crossed into app's A3 view. Phase 3.1
// (the DSL-only fallback that WOULD catch this) is gated off whenever an annotation-based entry
// point already populated the graph (exactly this case) — so NEITHER validation path saw
// HomeViewModel's constructor dependency on MissingDependency. Build succeeded with a real missing
// binding: MissingDependency has no definition anywhere.
//
// Fix: KoinIrExtension now unions dslHintGenerator.discoverDslDefinitionsFromHints() (reachability-
// filtered against this entry's modules()/includes() edges) into the dslDefinitions list A3
// validates, so a DSL module loaded at a typed entry gets the same requirement check a local DSL
// definition always got.
//
// EXPECTED: KOIN-D001 — Missing dependency: MissingDependency, required by HomeViewModel.

// MODULE: feature
// FILE: feature/Feature.kt
package feature

import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

interface MissingDependency

class HomeViewModel(missing: MissingDependency)

object FeatureUiModule {
    val providers = module {
        single<HomeViewModel>()
    }
}

// MODULE: app(feature)
// FILE: app/App.kt
package app

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import org.koin.plugin.module.dsl.startKoin
import feature.FeatureUiModule

@Singleton
class Marker

@Module
@ComponentScan("app")
class AppModule

@KoinApplication(modules = [AppModule::class])
object MyApp

fun main() {
    startKoin<MyApp> {
        modules(FeatureUiModule.providers)
    }
}

/* GENERATED_FIR_TAGS: classDeclaration, classReference, collectionLiteral, functionDeclaration, interfaceDeclaration,
lambdaLiteral, objectDeclaration, primaryConstructor, propertyDeclaration */
