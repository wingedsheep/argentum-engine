package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class OreRichStalactiteScenarioTest : ScenarioTestBase() {

    init {
        test("craft requires four red instant or sorcery cards") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ore-Rich Stalactite")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInGraveyard(1, "Shock")
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInGraveyard(1, "Fireball")
                .withCardInGraveyard(1, "Lava Spike")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Ore-Rich Stalactite")!!
            val craft = cardRegistry.getCard("Ore-Rich Stalactite")!!.script.activatedAbilities[1]
            val materials = listOf("Shock", "Lightning Bolt", "Fireball", "Lava Spike").map {
                game.findCardsInGraveyard(1, it).single()
            }
            game.execute(ActivateAbility(
                game.player1Id, source, craft.id,
                costPayment = AdditionalCostPayment(exiledCards = materials)
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Cosmium Catalyst") shouldBe true
            game.state.getExile(game.player1Id).toSet() shouldBe materials.toSet()
        }
    }
}
