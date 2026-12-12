package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** Vedalken Aethermage — An instant-speed bounce for a Sliver, or a Wizard from the library. */
class VedalkenAethermageScenarioTest : ScenarioTestBase() {

    init {
        test("flashed in on the opponent's turn, it can only return a Sliver") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Vedalken Aethermage")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(2, "Metallic Sliver")
                .withCardOnBattlefield(2, "Muscle Sliver")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Vedalken Aethermage").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            val metallic = game.findPermanent("Metallic Sliver")!!
            decision.legalTargets.values.flatten().toSet() shouldBe setOf(metallic, game.findPermanent("Muscle Sliver")!!)
            game.selectTargets(listOf(metallic)).error shouldBe null
            game.resolveStack()
            game.isInHand(2, "Metallic Sliver") shouldBe true
            game.isOnBattlefield("Muscle Sliver") shouldBe true
        }

        test("wizardcycling finds a Wizard card only") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Vedalken Aethermage")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Prodigal Sorcerer")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.typecycleCard(1, "Vedalken Aethermage").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            val wizard = game.findCardsInLibrary(1, "Prodigal Sorcerer").single()
            decision.options shouldContainExactly listOf(wizard)
            game.selectCards(listOf(wizard)).error shouldBe null
            game.isInHand(1, "Prodigal Sorcerer") shouldBe true
            game.isInGraveyard(1, "Vedalken Aethermage") shouldBe true
        }
    }
}
