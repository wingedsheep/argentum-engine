package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class ManaWebScenarioTest : ScenarioTestBase() {
    init {
        test("a dual land taps lands of either color only for its controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mana Web")
                .withCardOnBattlefield(1, "Tropical Island")
                .withCardOnBattlefield(2, "Taiga")
                .withCardOnBattlefield(2, "Mountain")
                .withCardOnBattlefield(2, "Forest")
                .withCardOnBattlefield(2, "Island")
                .withActivePlayer(2)
                .build()
            val taiga = game.findPermanent("Taiga")!!
            val tap = game.getLegalActions(2).map { it.action }.filterIsInstance<ActivateAbility>().first { it.sourceId == taiga }
            game.execute(tap).error shouldBe null
            fun tapped(name: String) = game.state.getEntity(game.findPermanent(name)!!)!!.has<TappedComponent>()
            tapped("Mountain") shouldBe false
            game.resolveStack()
            tapped("Mountain") shouldBe true
            tapped("Forest") shouldBe true
            tapped("Island") shouldBe false
            tapped("Tropical Island") shouldBe false
        }

        fun TestGame.tapped(name: String) = state.getEntity(findPermanent(name)!!)!!.has<TappedComponent>()

        test("a land that spends its last counter is read as it left the battlefield") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mana Web")
                .withCardOnBattlefield(2, "Gemstone Mine")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Crystal Vein")
                .withActivePlayer(2)
                .build()
            val mine = game.findPermanent("Gemstone Mine")!!
            game.state = game.state.updateEntity(mine) {
                it.with(CountersComponent(mapOf(CounterType.MINING to 1)))
            }
            game.execute(ActivateAbility(
                game.player2Id, mine, cardRegistry.getCard("Gemstone Mine")!!.activatedAbilities.single().id,
                manaColorChoice = Color.RED
            )).error shouldBe null
            game.isInGraveyard(2, "Gemstone Mine") shouldBe true
            game.resolveStack()
            // Any color, so the Island too, though the mana made was red. Never colorless.
            game.tapped("Island") shouldBe true
            game.tapped("Crystal Vein") shouldBe false
        }

        test("a land sacrificed for colorless mana taps the lands that make colorless") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mana Web")
                .withCardOnBattlefield(2, "Crystal Vein")
                .withCardOnBattlefield(2, "Wasteland")
                .withCardOnBattlefield(2, "Island")
                .withActivePlayer(2)
                .build()
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent("Crystal Vein")!!,
                cardRegistry.getCard("Crystal Vein")!!.activatedAbilities[1].id
            )).error shouldBe null
            game.isInGraveyard(2, "Crystal Vein") shouldBe true
            game.resolveStack()
            game.tapped("Wasteland") shouldBe true
            game.tapped("Island") shouldBe false
        }

        test("sacrificing the tapped land in response does not save the others") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mana Web")
                .withCardOnBattlefield(2, "Zuran Orb")
                .withCardOnBattlefield(2, "Taiga")
                .withCardOnBattlefield(2, "Forest")
                .withCardOnBattlefield(2, "Island")
                .withActivePlayer(2)
                .build()
            val taiga = game.findPermanent("Taiga")!!
            val tap = game.getLegalActions(2).map { it.action }.filterIsInstance<ActivateAbility>().first { it.sourceId == taiga }
            game.execute(tap).error shouldBe null
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent("Zuran Orb")!!,
                cardRegistry.getCard("Zuran Orb")!!.activatedAbilities.single().id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(taiga))
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Taiga") shouldBe true
            game.tapped("Forest") shouldBe true
            game.tapped("Island") shouldBe false
        }
    }
}
