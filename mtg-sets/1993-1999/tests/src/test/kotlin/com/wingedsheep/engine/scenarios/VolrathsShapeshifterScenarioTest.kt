package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class VolrathsShapeshifterScenarioTest : ScenarioTestBase() {
    init {
        test("A noncreature discarded with the retained ability restores the printed characteristics") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withCardInHand(1, "Forest")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInGraveyard(1, "Serra Angel")
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            val id = game.findPermanent("Serra Angel")!!
            game.state.projectedState.getPower(id) shouldBe 4
            game.execute(ActivateAbility(
                game.player1Id, id, cardRegistry.getCard("Volrath's Shapeshifter")!!.activatedAbilities.first().id
            )).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(game.findCardsInHand(1, "Forest"))
                game.resolveStack()
            }
            game.isInGraveyard(1, "Forest") shouldBe true
            game.findPermanent("Volrath's Shapeshifter") shouldBe id
            game.state.projectedState.getPower(id) shouldBe 0
        }

        test("Changing into a creature with an enters ability does not trigger it") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withCardInHand(1, "Venerable Monk")
                .withLandsOnBattlefield(1, "Island", 5)
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            val id = game.findPermanent("Volrath's Shapeshifter")!!
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Volrath's Shapeshifter")!!,
                cardRegistry.getCard("Volrath's Shapeshifter")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(game.findCardsInHand(1, "Venerable Monk"))
                game.resolveStack()
            }
            game.findPermanent("Venerable Monk") shouldBe id
            game.getLifeTotal(1) shouldBe 20
        }

        test("A destroyed Shapeshifter returns to its printed identity in the graveyard") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.findCardsInGraveyard(1, "Volrath's Shapeshifter").size shouldBe 1
            game.findCardsInGraveyard(1, "Grizzly Bears").size shouldBe 1
        }
        // CR 614.12: it enters with the replacement effects of the text it will have there.
        test("Cast with a Spike on top, it enters with that card's counters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInGraveyard(1, "Spike Feeder")
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Spike Feeder")!!) shouldBe 2
        }
        test("Put onto the battlefield by an effect, it enters with that card's counters too") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Spike Feeder")
                .withCardInGraveyard(1, "Volrath's Shapeshifter")
                .withCardInHand(1, "Reanimate")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .build()
            val card = game.findCardsInGraveyard(1, "Volrath's Shapeshifter").single()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Reanimate").single(),
                listOf(ChosenTarget.Card(card, game.player1Id, Zone.GRAVEYARD))
            )).error shouldBe null
            game.resolveStack()
            // Reanimate is now the top card, so only the two counters are left of the Spike.
            val id = game.findPermanent("Volrath's Shapeshifter")!!
            game.state.projectedState.getPower(id) shouldBe 2
            game.state.projectedState.getToughness(id) shouldBe 3
        }
        test("Entering with a creature's text, that creature's enters ability triggers") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInGraveyard(1, "Venerable Monk")
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 22
        }
        test("Becoming a copy of another creature ends the text until the copy effect does") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volrath's Shapeshifter")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(2, "Mirrorweave")
                .withLandsOnBattlefield(2, "Island", 4)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
            game.castSpell(1, "Volrath's Shapeshifter").error shouldBe null
            game.resolveStack()
            val id = game.findPermanent("Serra Angel")!!
            game.passPriority()
            game.castSpell(2, "Mirrorweave", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.state.getEntity(id)!!.get<CardComponent>()!!.name shouldBe "Grizzly Bears"
            game.state.projectedState.hasKeyword(id, Keyword.FLYING) shouldBe false
            game.state.projectedState.getPower(id) shouldBe 2
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getEntity(id)!!.get<CardComponent>()!!.name shouldBe "Serra Angel"
            game.state.projectedState.getPower(id) shouldBe 4
        }
    }
}
