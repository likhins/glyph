package dev.glyph.haptics

/** Platform-free so domain and UI state stay portable. */
interface HapticEngine {
    fun tick()
    fun detent()
    fun lockToggle()
}
