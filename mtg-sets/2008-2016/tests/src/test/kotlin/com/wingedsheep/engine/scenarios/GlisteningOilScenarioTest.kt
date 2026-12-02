package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Glistening Oil (NPH #62) — {B}{B} Enchantment — Aura.
 *
 *   Enchant creature
 *   Enchanted creature has infect.
 *   At the beginning of your upkeep, put a -1/-1 counter on enchanted creature.
 *   When this Aura is put into a graveyard from the battlefield, return it to its owner's hand.
 */
class GlisteningOilScenarioTest : ScenarioTestBase() {

    private fun TestGame.minusCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

    private fun TestGame.passToNextUpkeep() {
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
    }

    /** Player 1's Oil on Player 2's creature, on Player 1's main phase. */
    private fun oilOnOpposing(creature: String, vararg hand: String): TestGame {
        val builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(2, creature)
            .withCardAttachedTo(1, "Glistening Oil", creature)
            .withLandsOnBattlefield(1, "Forest", 2)
            .withLandsOnBattlefield(1, "Swamp", 2)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        hand.forEach { builder.withCardInHand(1, it) }
        repeat(3) {
            builder.withCardInLibrary(1, "Swamp")
            builder.withCardInLibrary(2, "Forest")
        }
        return builder.build()
    }

    init {
        test("grants infect and adds a -1/-1 counter only on the Aura controller's upkeep") {
            val game = oilOnOpposing("Grizzly Bears")
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(bears, Keyword.INFECT) shouldBe true

            game.passToNextUpkeep()
            game.state.activePlayerId shouldBe game.player2Id
            game.resolveStack()
            game.minusCounters(bears) shouldBe 0

            game.passToNextUpkeep()
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()
            game.minusCounters(bears) shouldBe 1
            game.state.projectedState.getPower(bears) shouldBe 1
            game.state.projectedState.getToughness(bears) shouldBe 1
        }

        test("the counter that kills an opponent's creature sends the Oil back to its owner's hand") {
            val game = oilOnOpposing("Savannah Lions")
            game.passToNextUpkeep()
            game.passToNextUpkeep()
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()

            game.isInGraveyard(2, "Savannah Lions") shouldBe true
            game.isInGraveyard(1, "Glistening Oil") shouldBe false
            game.isInHand(1, "Glistening Oil") shouldBe true
            game.isInHand(2, "Glistening Oil") shouldBe false
        }

        test("destroying the Oil itself also returns it, leaving the creature without infect") {
            val game = oilOnOpposing("Grizzly Bears", "Naturalize")
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Naturalize", game.findPermanent("Glistening Oil")!!).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Glistening Oil") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.state.projectedState.hasKeyword(bears, Keyword.INFECT) shouldBe false
        }

        test("it returns to its owner's hand even while an opponent controls it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Glistening Oil", "Grizzly Bears")
                .withCardInHand(2, "Confiscate")
                .withCardInHand(2, "Doom Blade")
                .withLandsOnBattlefield(2, "Island", 6)
                .withLandsOnBattlefield(2, "Swamp", 6)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val oil = game.findPermanent("Glistening Oil")!!
            game.castSpell(2, "Confiscate", oil).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(oil) shouldBe game.player2Id

            game.castSpell(2, "Doom Blade", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Glistening Oil") shouldBe true
            game.isInHand(2, "Glistening Oil") shouldBe false
        }
    }
}
