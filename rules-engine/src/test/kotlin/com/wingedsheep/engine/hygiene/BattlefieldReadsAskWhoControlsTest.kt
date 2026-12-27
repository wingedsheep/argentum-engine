package com.wingedsheep.engine.hygiene

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import java.io.File

/**
 * "Permanents this player controls" is a question for the projection: a stolen permanent stays in the
 * battlefield zone of the player it entered under, and a control-changing effect only shows in
 * [com.wingedsheep.engine.state.GameState.projectedState]. `getBattlefield(playerId)` reads that zone,
 * so a stolen Future Sight once kept working for the player who had lost it and never for the thief.
 *
 * If this fails: use `state.controlledBattlefield(playerId)` for what a player controls,
 * `state.getBattlefield()` for every permanent, and `state.controllerOf(id)` for one permanent.
 */
class BattlefieldReadsAskWhoControlsTest : FunSpec({

    test("engine rules never read a player's battlefield zone to learn what they control") {
        val perPlayerRead = Regex("""\bgetBattlefield\(\s*\w|\bgetZone\([^)]+,\s*Zone\.BATTLEFIELD\)""")
        val root = listOf(File("rules-engine/src/main/kotlin"), File("src/main/kotlin")).first { it.isDirectory }

        root.walkTopDown()
            .filter { it.extension == "kt" && it.name != "GameState.kt" }
            .flatMap { file ->
                file.readLines().withIndex()
                    .filter { (_, line) -> perPlayerRead.containsMatchIn(line) }
                    .map { (index, line) -> "${file.name}:${index + 1}: ${line.trim()}" }
            }
            .toList()
            .shouldBeEmpty()
    }
})
