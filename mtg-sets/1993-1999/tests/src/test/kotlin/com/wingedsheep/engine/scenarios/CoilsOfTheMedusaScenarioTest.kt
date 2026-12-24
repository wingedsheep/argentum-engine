package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CoilsOfTheMedusaScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificing the Aura destroys an ordinary blocker") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Coils of the Medusa", "Grizzly Bears")
                .withCardOnBattlefield(2, "Centaur Courser")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Centaur Courser" to listOf("Grizzly Bears"))).error shouldBe null
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Coils of the Medusa")!!,
                cardRegistry.getCard("Coils of the Medusa")!!.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Coils of the Medusa") shouldBe true
            game.isInGraveyard(2, "Centaur Courser") shouldBe true
        }

        test("sacrificing the Aura spares a Wall blocker") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Coils of the Medusa", "Grizzly Bears")
                .withCardOnBattlefield(2, "Wall of Granite")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Granite" to listOf("Grizzly Bears"))).error shouldBe null
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Coils of the Medusa")!!,
                cardRegistry.getCard("Coils of the Medusa")!!.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Coils of the Medusa") shouldBe true
            game.isInGraveyard(2, "Wall of Granite") shouldBe false
        }
    }
}
