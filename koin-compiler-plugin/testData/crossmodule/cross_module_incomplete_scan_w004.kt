// RUN_PIPELINE_TILL: BACKEND
// Regression for https://github.com/InsertKoinIO/koin-compiler-plugin/issues/85.
//
// `feature.FeatureModule` has @ComponentScan over a package with zero annotated classes — an
// ordinary, common shape (a module that contributes nothing of its own). Originally this was
// indistinguishable downstream from "scan hints unavailable" (both produce scanDefinitionsFound=
// false), so KoinAnnotationProcessor.collectDefinitionsFromDependencyModule conservatively marked
// the module incomplete and CompileSafetyValidator.validateFullGraph withheld ALL validation for
// this entry point — silently (KoinPluginLogger.debug only, invisible at default log level).
// app.NeedsMissing depends on app.MissingDependency, which has no definition anywhere — a real
// KOIN-D001 — but it never fired, and nothing else did either.
//
// Two-stage fix:
//  1. KOIN-W004 discloses the skip whenever it genuinely happens (see IncompleteGraphSkipped) —
//     no more silent green build.
//  2. The producer now emits a keep-alive marker hint (moduleScanMarkerHintFunctionName) when a
//     @ComponentScan module's scan finds nothing, so a downstream consumer can tell "scanned,
//     found nothing" apart from "hints truly unavailable". FeatureModule's scan hits this marker,
//     so it's now correctly treated as COMPLETE — full-graph validation runs and correctly emits
//     KOIN-D001 for the real missing dependency. KOIN-W004 no longer fires here: this scenario
//     is exactly the "ordinary root aggregator with an empty local scan" shape the marker exists
//     to stop misclassifying as incomplete.
//
// EXPECTED: KOIN-D001 for NeedsMissing's missing MissingDependency. No KOIN-W004 — the graph
// WAS fully verified.

// MODULE: feature
// FILE: feature/Feature.kt
package feature

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module
@ComponentScan("feature.empty")
class FeatureModule

// MODULE: app(feature)
// FILE: app/App.kt
package app

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import org.koin.plugin.module.dsl.startKoin
import feature.FeatureModule

class MissingDependency

@Singleton
class NeedsMissing(val missing: MissingDependency)

@Module
@ComponentScan("app")
class AppLocalModule

@KoinApplication(modules = [AppLocalModule::class, FeatureModule::class])
object MyApp

fun main() {
    startKoin<MyApp> { }
}

/* GENERATED_FIR_TAGS: classDeclaration, classReference, collectionLiteral, functionDeclaration, lambdaLiteral,
objectDeclaration, primaryConstructor, propertyDeclaration */
