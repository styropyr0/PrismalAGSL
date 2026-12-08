package com.styropyr0.prismal

internal actual val platformPipeline: PrismalGlassPipeline
    get() = PrismalGlassPipeline.Liquid

internal actual fun isPlatformSupported(): Boolean = true

internal actual fun canClipToPathOutline(): Boolean = true

internal actual fun needsGlassLayerRefresh(): Boolean = false
