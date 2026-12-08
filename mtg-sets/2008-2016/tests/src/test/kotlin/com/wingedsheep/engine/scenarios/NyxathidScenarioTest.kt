package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Nyxathid (CON #49) — "As this creature enters, choose an opponent. This creature gets -1/-1 for
 * each card in the chosen player's hand."
 *
 * First card to read [com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent] inside a
 * projected dynamic P/T static: the shrink must follow the chosen player's hand (not its
 * controller's) as it changes, and read zero when no player was chosen.
 */
class NyxathidScenarioTest : ScenarioTestBase() {

    init {
        test("casting it asks for an opponent and it shrinks by that player's hand, not its controller's") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Nyxathid")
                .withCardsInHand(1, "Swamp", 4)
                .withCardsInHand(2, "Swamp", 3)
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Nyxathid").error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(decision.id, 0)).error shouldBe null
            game.resolveStack()

            val nyxathid = game.findPermanent("Nyxathid")!!
            game.state.getEntity(nyxathid)!!.chosenOpponent() shouldBe game.player2Id

            val projected = game.state.projectedState
            withClue("7/7 minus the chosen opponent's three cards; its controller's four cards don't count") {
                projected.getPower(nyxathid) shouldBe 4
                projected.getToughness(nyxathid) shouldBe 4
            }
        }

        test("it grows as the chosen player's hand empties") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Nyxathid")
                .withCardsInHand(2, "Swamp", 2)
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Nyxathid").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(decision.id, 0)).error shouldBe null
            game.resolveStack()

            val nyxathid = game.findPermanent("Nyxathid")!!
            game.state.projectedState.getPower(nyxathid) shouldBe 5

            val hand = ZoneKey(game.player2Id, Zone.HAND)
            val graveyard = ZoneKey(game.player2Id, Zone.GRAVEYARD)
            game.state.getHand(game.player2Id).forEach { card ->
                game.state = game.state.removeFromZone(hand, card).addToZone(graveyard, card)
            }

            val projected = game.state.projectedState
            projected.getPower(nyxathid) shouldBe 7
            projected.getToughness(nyxathid) shouldBe 7
        }

        test("with no player chosen (as for a copy) it is an unmodified 7/7") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Nyxathid")
                .withCardsInHand(2, "Swamp", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val nyxathid = game.findPermanent("Nyxathid")!!
            game.state.getEntity(nyxathid)!!.chosenOpponent() shouldBe null

            val projected = game.state.projectedState
            projected.getPower(nyxathid) shouldBe 7
            projected.getToughness(nyxathid) shouldBe 7
        }
    }
}
