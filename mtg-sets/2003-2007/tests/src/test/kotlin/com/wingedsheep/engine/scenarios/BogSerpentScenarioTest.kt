package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Bog Serpent (PLC #84): attacks only into a Swamp, and is sacrificed while you control none.
 */
class BogSerpentScenarioTest : ScenarioTestBase() {

    private fun board(mine: String, theirs: String): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Bog Serpent")
        .withLandsOnBattlefield(1, mine, 1)
        .withLandsOnBattlefield(2, theirs, 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("can't attack a player who controls no Swamp") {
            val game = board(mine = "Swamp", theirs = "Island")
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Bog Serpent" to 2)).error shouldNotBe null
        }

        test("can attack a player who controls a Swamp") {
            val game = board(mine = "Swamp", theirs = "Swamp")
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            withClue("your own Swamp keeps it") { game.isOnBattlefield("Bog Serpent") shouldBe true }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Bog Serpent" to 2)).error shouldBe null
        }

        test("an opponent's Swamp doesn't keep it: it is sacrificed while you control none") {
            val game = board(mine = "Island", theirs = "Swamp")
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.isInGraveyard(1, "Bog Serpent") shouldBe true
        }
    }
}
