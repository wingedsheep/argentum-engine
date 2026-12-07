package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Godtracker of Jund (Alara Reborn #55) — {1}{R}{G} Creature — Elf Shaman 2/2.
 *
 * "Whenever a creature you control with power 5 or greater enters, you may put a +1/+1 counter
 * on this creature."
 */
class GodtrackerOfJundScenarioTest : ScenarioTestBase() {

    private fun TestGame.plusOnes(entityId: EntityId): Int =
        state.getEntity(entityId)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    private fun board(spell: String) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Godtracker of Jund")
        .withCardInHand(1, spell)
        .withLandsOnBattlefield(1, "Forest", 6)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("a power-6 creature entering under your control offers a +1/+1 counter") {
            val game = board("Craw Wurm")
            val godtracker = game.findPermanent("Godtracker of Jund")!!

            game.castSpell(1, "Craw Wurm").error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            game.plusOnes(godtracker) shouldBe 1
        }

        test("a small creature entering doesn't trigger it") {
            val game = board("Grizzly Bears")
            val godtracker = game.findPermanent("Godtracker of Jund")!!

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.plusOnes(godtracker) shouldBe 0
        }
    }
}
