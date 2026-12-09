// File: app/src/main/java/com/quillora/novelwriter/core/theme/AppDesign.kt
// Visual design systems layered on top of the color themes.

package com.quillora.novelwriter.core.theme

enum class AppDesign(val label: String) {
    /** The original Quillora look (paper-style, balanced radii). */
    CLASSIC("Classic"),

    /** Material 3 / Material You — dynamic color on Android 12+, bold rounded shapes. */
    MATERIAL("Material You"),

    /** iOS Liquid Glass — translucent surfaces and soft extra-large shapes. */
    GLASS("Liquid Glass"),

    /** Modern — crisp flat surfaces with tight radii and strong accents. */
    MODERN("Modern"),
}
