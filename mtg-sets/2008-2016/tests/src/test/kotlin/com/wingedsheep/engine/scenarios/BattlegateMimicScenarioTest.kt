package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Battlegate Mimic (EVE #133) — {1}{R/W} Creature — Shapeshifter 2/1.
 *
 *   Whenever you cast a spell that's both red and white, this creature has base power and
 *   toughness 4/2 until end of turn and gains first strike until end of turn.
 *
 * Covers the Mimic cycle's shape: a mono-coloured spell of one of the two colours does not trigger
 * it, a spell that is both colours does (base 4/2 + first strike), and both wear off at end of turn.
 */
class BattlegateMimicScenarioTest : ScenarioTestBase() {

    init {
        test("becomes 4/2 first strike only when a red-and-white spell is cast, until end of turn") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Battlegate Mimic")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInHand(1, "Raging Goblin")
                .withCardInHand(1, "Hearthfire Hobgoblin")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val mimic = game.findPermanent("Battlegate Mimic")!!
            fun power() = game.state.projectedState.getPower(mimic)
            fun toughness() = game.state.projectedState.getToughness(mimic)
            fun firstStrike() = game.state.projectedState.hasKeyword(mimic, Keyword.FIRST_STRIKE)

            power() shouldBe 2
            toughness() shouldBe 1

            // A mono-red spell is not both colours: no trigger.
            game.castSpell(1, "Raging Goblin").error shouldBe null
            game.resolveStack()
            power() shouldBe 2
            toughness() shouldBe 1
            firstStrike() shouldBe false

            // A red-and-white hybrid spell triggers it.
            game.castSpell(1, "Hearthfire Hobgoblin").error shouldBe null
            game.resolveStack()
            power() shouldBe 4
            toughness() shouldBe 2
            firstStrike() shouldBe true

            // Both effects end at end of turn.
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            power() shouldBe 2
            toughness() shouldBe 1
            firstStrike() shouldBe false
        }
    }
}
