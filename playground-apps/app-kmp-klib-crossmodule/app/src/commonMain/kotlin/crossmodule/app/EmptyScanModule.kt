package crossmodule.app

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

// Native (KLIB) coverage for the keep-alive scan marker (issue #85): this module's @ComponentScan
// covers a package with zero annotated classes, forcing generateModuleScanHints to emit the
// zero-parameter marker hint (moduleScanMarkerHintFunctionName) instead of a real definition hint.
// A zero-parameter synthetic function is the first thing this marker mechanism ever emits, so it
// needs the same wasmJs/iosArm64 KLIB-serialization proof the rest of the hint machinery gets here.
@Module
@ComponentScan("crossmodule.app.empty")
class EmptyScanModule
