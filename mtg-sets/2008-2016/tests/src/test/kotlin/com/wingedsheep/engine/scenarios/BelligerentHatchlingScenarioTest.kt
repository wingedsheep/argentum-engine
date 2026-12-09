package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Belligerent Hatchling (EVE #134) — {3}{R/W} Creature — Elemental 6/6, first strike.
 *
 *   This creature enters with four -1/-1 counters on it.
 *   Whenever you cast a red spell, remove a -1/-1 counter from this creature.
 *   Whenever you cast a white spell, remove a -1/-1 counter from this creature.
 *
 * Covers the Hatchling cycle's shape: one counter per matching-colour cast, two for a spell that is
 * both colours (both triggers fire), none for an off-colour spell.
 */
class BelligerentHatchlingScenarioTest : ScenarioTestBase() {

    init {
        test("sheds -1/-1 counters as red and white spells are cast") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withLandsOnBattlefield(1, "Mountain", 8)
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardInHand(1, "Belligerent Hatchling")
                .withCardInHand(1, "Raging Goblin")
                .withCardInHand(1, "Hearthfire Hobgoblin")
                .withCardInHand(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Belligerent Hatchling").error shouldBe null
            game.resolveStack()

            val hatchling = game.findPermanent("Belligerent Hatchling")!!
            fun counters() = game.state.getEntity(hatchling)?.get<CountersComponent>()
                ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

            counters() shouldBe 4
            game.state.projectedState.getPower(hatchling) shouldBe 2
            game.state.projectedState.getToughness(hatchling) shouldBe 2

            // A red spell: one counter comes off.
            game.castSpell(1, "Raging Goblin").error shouldBe null
            game.resolveStack()
            counters() shouldBe 3

            // A red-and-white hybrid spell triggers both abilities: two counters come off.
            game.castSpell(1, "Hearthfire Hobgoblin").error shouldBe null
            game.resolveStack()
            counters() shouldBe 1
            game.state.projectedState.getPower(hatchling) shouldBe 5
            game.state.projectedState.getToughness(hatchling) shouldBe 5

            // An off-colour spell does nothing.
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            counters() shouldBe 1
        }
    }
}
