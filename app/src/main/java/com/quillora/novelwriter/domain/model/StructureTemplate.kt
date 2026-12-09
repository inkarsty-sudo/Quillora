// File: app/src/main/java/com/quillora/novelwriter/domain/model/StructureTemplate.kt
// Story-structure templates; each beat becomes a scene skeleton with a goal.

package com.quillora.novelwriter.domain.model

/**
 * Classic story structures whose beats can be appended as outline scenes.
 * Beat values are (title, summary) pairs used as scene title and goal.
 */
enum class StructureTemplate(val displayName: String, val beats: List<Pair<String, String>>) {
    THREE_ACT(
        displayName = "Three Act",
        beats = listOf(
            "Act I — Setup" to "Introduce the protagonist, world and stakes.",
            "Inciting Incident" to "An event disrupts the ordinary world.",
            "Act II — Confrontation" to "Rising obstacles and escalating conflict.",
            "Midpoint" to "A reversal redefines the goal and raises the stakes.",
            "Act III — Crisis" to "The darkest moment; everything is at risk.",
            "Climax" to "The final confrontation decides the outcome.",
            "Resolution" to "Aftermath and the new normal.",
        ),
    ),
    SAVE_THE_CAT(
        displayName = "Save the Cat",
        beats = listOf(
            "Opening Image" to "A snapshot of the hero's flawed world.",
            "Theme Stated" to "The story's question is hinted at.",
            "Set-Up" to "Characters, world and flaw are established.",
            "Catalyst" to "The life-changing event happens.",
            "Debate" to "The hero hesitates and weighs the call.",
            "Break into Two" to "The hero commits to the new path.",
            "B Story" to "A relationship carries the theme.",
            "Fun and Games" to "The promise of the premise plays out.",
            "Midpoint" to "A false victory or false defeat raises stakes.",
            "Bad Guys Close In" to "Pressure mounts from all sides.",
            "All Is Lost" to "The lowest point; something breaks.",
            "Dark Night of the Soul" to "The hero processes the loss.",
            "Break into Three" to "The solution is found — thanks to the theme.",
            "Finale" to "The hero applies the lesson and wins (or loses).",
            "Final Image" to "A mirror of the opening, showing change.",
        ),
    ),
    HEROS_JOURNEY(
        displayName = "Hero's Journey",
        beats = listOf(
            "Ordinary World" to "The hero's everyday life.",
            "Call to Adventure" to "A challenge appears.",
            "Refusal of the Call" to "Fear or duty holds the hero back.",
            "Meeting the Mentor" to "Guidance and gifts are given.",
            "Crossing the Threshold" to "The hero enters the special world.",
            "Tests, Allies, Enemies" to "The rules of the new world are learned.",
            "Approach to the Inmost Cave" to "Preparation for the central ordeal.",
            "The Ordeal" to "The hero faces the greatest fear.",
            "Reward" to "The hero seizes the treasure or knowledge.",
            "The Road Back" to "The journey home begins — with pursuit.",
            "Resurrection" to "A final test proves the transformation.",
            "Return with the Elixir" to "The hero returns changed, carrying a gift.",
        ),
    ),
    SEVEN_POINT(
        displayName = "Seven Point",
        beats = listOf(
            "Hook" to "The starting state of the protagonist.",
            "Plot Turn 1" to "The conflict is set in motion.",
            "Pinch Point 1" to "The antagonist's pressure is felt.",
            "Midpoint" to "The protagonist moves from reaction to action.",
            "Pinch Point 2" to "The antagonist strikes hard; all seems lost.",
            "Plot Turn 2" to "The final piece for victory arrives.",
            "Resolution" to "The conflict is resolved.",
        ),
    ),
}
