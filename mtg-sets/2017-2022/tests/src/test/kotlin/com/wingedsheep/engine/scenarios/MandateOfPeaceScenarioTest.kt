package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AbilityCounteredEvent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class MandateOfPeaceScenarioTest : ScenarioTestBase() {
    init {
        test("combat ends immediately, removing attackers and preserving the same turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Mandate of Peace")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            game.castSpell(1, "Mandate of Peace").error shouldNotBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.castSpell(1, "Mandate of Peace").error shouldBe null
            game.resolveStack()
            game.state.phase shouldBe Phase.POSTCOMBAT_MAIN
            game.state.activePlayerId shouldBe game.player1Id
            game.getLifeTotal(2) shouldBe 20
            game.isInExile(1, "Mandate of Peace") shouldBe true
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)!!.has<AttackingComponent>() shouldBe false
        }

        for (uncounterable in listOf(false, true)) {
            val condition = if (uncounterable) "with Spider-Punk" else "without Spider-Punk"
            test("ending combat removes an attack trigger without countering it $condition") {
                val setup = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Hellrider")
                    .withCardInHand(1, "Mandate of Peace")
                    .withLandsOnBattlefield(1, "Plains", 2)
                if (uncounterable) setup.withCardOnBattlefield(2, "Spider-Punk")
                val game = setup.build()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Hellrider" to 2)).error shouldBe null
                val trigger = game.state.stack.single()

                game.castSpell(1, "Mandate of Peace").error shouldBe null
                val events = game.resolveStack().flatMap { it.events }

                game.state.phase shouldBe Phase.POSTCOMBAT_MAIN
                game.state.stack.isEmpty() shouldBe true
                game.state.getEntity(trigger) shouldBe null
                game.getLifeTotal(2) shouldBe 20
                events.any { it is AbilityCounteredEvent } shouldBe false
            }
        }
    }
}
