package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.c19.cards.AtlaPalaniNestTender
import com.wingedsheep.mtg.sets.definitions.som.cards.CullingDais
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.CommanderEligibility
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

class AtlaPalaniNestTenderScenarioTest : ScenarioTestBase() {
    private val atla = AtlaPalaniNestTender.name

    private fun withAtla() = scenario().withPlayers()
        .withCardOnBattlefield(1, atla)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.activateAtla() {
        val source = findPermanent(atla)!!
        execute(ActivateAbility(player1Id, source, AtlaPalaniNestTender.activatedAbilities.single().id))
            .error shouldBe null
        state.getEntity(source)!!.has<TappedComponent>() shouldBe true
    }

    private fun TestGame.resolveEggTriggers() {
        resolveStack()
        (getPendingDecision() as? OrderTriggersDecision)?.let {
            submitDecision(TriggerOrderResponse(it.id, it.triggers.indices.toList())).error shouldBe null
            resolveStack()
        }
        hasPendingDecision() shouldBe false
        state.stack.size shouldBe 0
    }

    init {
        test("Atla can command a red, green and white deck") {
            CommanderEligibility.isLegalCommander(AtlaPalaniNestTender) shouldBe true
            AtlaPalaniNestTender.colorIdentity shouldBe setOf(Color.RED, Color.GREEN, Color.WHITE)
        }

        test("sacrificing the Egg puts only the first creature onto the battlefield and bottoms the rest") {
            val game = withAtla()
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(1, "Culling Dais")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Sol Ring")
                .withCardInLibrary(1, "Ripjaw Raptor")
                .withCardInLibrary(1, "Polyraptor")
                .build()
            game.activateAtla()
            game.resolveStack()
            val egg = game.findPermanent("Egg Token")!!
            val projected = game.state.projectedState
            projected.getPower(egg) shouldBe 0
            projected.getToughness(egg) shouldBe 1
            projected.hasKeyword(egg, Keyword.DEFENDER) shouldBe true

            val library = game.state.getLibrary(game.player1Id)
            game.execute(
                ActivateAbility(
                    game.player1Id, game.findPermanent("Culling Dais")!!, CullingDais.activatedAbilities.first().id,
                    costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(egg))
                )
            ).error shouldBe null
            val reveals = game.resolveStack().flatMap { it.events }.filterIsInstance<CardsRevealedEvent>()
            reveals.single().cardIds shouldBe library.take(3)
            game.isOnBattlefield("Ripjaw Raptor") shouldBe true
            val remaining = game.state.getLibrary(game.player1Id)
            remaining.first() shouldBe library.last()
            remaining.drop(1) shouldContainExactlyInAnyOrder library.take(2)
        }

        test("a simultaneous wipe sees both Eggs including Atla herself under Maskwood Nexus") {
            val game = withAtla()
                .withCardOnBattlefield(1, "Maskwood Nexus")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardInLibrary(1, "Ripjaw Raptor")
                .withCardInLibrary(1, "Polyraptor")
                .withCardInLibrary(1, "Hill Giant")
                .build()
            game.castSpell(1, "Wrath of God").error shouldBe null
            game.resolveEggTriggers()
            game.isInGraveyard(1, atla) shouldBe true
            game.isOnBattlefield("Ripjaw Raptor") shouldBe true
            game.isOnBattlefield("Polyraptor") shouldBe true
            game.findCardsInLibrary(1, "Hill Giant").size shouldBe 1
        }

        test("no creature in the library reveals everything and returns every card") {
            val game = withAtla()
                .withCardOnBattlefield(1, "Aether Flash")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Sol Ring")
                .build()
            val library = game.state.getLibrary(game.player1Id)
            game.activateAtla()
            val reveals = game.resolveStack().flatMap { it.events }.filterIsInstance<CardsRevealedEvent>()
            game.isOnBattlefield("Egg Token") shouldBe false
            reveals.single().cardIds shouldBe library
            game.state.getLibrary(game.player1Id) shouldContainExactlyInAnyOrder library
        }

        test("Harmonic Prodigy doubles the Shaman trigger when an Egg dies") {
            val game = withAtla()
                .withCardOnBattlefield(1, "Harmonic Prodigy")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Shock")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .build()
            game.activateAtla()
            game.resolveStack()
            game.castSpell(1, "Shock", game.findPermanent("Egg Token")!!).error shouldBe null
            game.resolveEggTriggers()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("an opponent's Egg dying does not hatch a creature for Atla") {
            val game = withAtla()
                .withCardOnBattlefield(2, "Dragon Egg")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Polyraptor")
                .build()
            game.castSpell(1, "Shock", game.findPermanent("Dragon Egg")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Dragon Egg") shouldBe true
            game.isOnBattlefield("Dragon Token") shouldBe true
            game.isOnBattlefield("Polyraptor") shouldBe false
        }
    }
}
