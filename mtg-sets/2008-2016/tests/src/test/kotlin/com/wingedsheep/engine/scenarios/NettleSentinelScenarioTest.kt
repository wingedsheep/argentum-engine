package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Nettle Sentinel (EVE #71) — {G} Creature — Elf Warrior 2/2.
 *
 *   This creature doesn't untap during your untap step.
 *   Whenever you cast a green spell, you may untap this creature.
 */
class NettleSentinelScenarioTest : ScenarioTestBase() {

    init {
        fun gameWith(spell: String, land: String) = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Nettle Sentinel", tapped = true)
            .withCardInHand(1, spell)
            .withLandsOnBattlefield(1, land, 2)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("casting a green spell lets you untap it") {
            val game = gameWith("Grizzly Bears", "Forest")
            val sentinel = game.findPermanent("Nettle Sentinel")!!

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.state.getEntity(sentinel)?.has<TappedComponent>() shouldBe false
        }

        test("a nongreen spell doesn't untap it") {
            val game = gameWith("Raging Goblin", "Mountain")
            val sentinel = game.findPermanent("Nettle Sentinel")!!

            game.castSpell(1, "Raging Goblin").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.state.getEntity(sentinel)?.has<TappedComponent>() shouldBe true
        }
    }
}
