package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TimeAndTideScenarioTest : ScenarioTestBase() {
    init {
        test("an attacker that phases out and back in during combat no longer attacks") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Breezekeeper")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardsInHand(1, "Time and Tide", 2)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Breezekeeper" to 2, "Grizzly Bears" to 2)).error shouldBe null
            val attacker = game.findPermanent("Breezekeeper")!!
            game.state.getEntity(attacker)!!.has<AttackingComponent>() shouldBe true
            repeat(2) {
                game.castSpell(1, "Time and Tide").error shouldBe null
                game.resolveStack()
            }
            game.findPermanent("Breezekeeper") shouldBe attacker
            game.state.getEntity(attacker)!!.has<AttackingComponent>() shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 18
        }

        test("a creature that phases in does not phase back out in the same event") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Breezekeeper")
                .withCardAttachedTo(1, "Holy Strength", "Breezekeeper")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardsInHand(1, "Time and Tide", 2)
                .build()
            val creature = game.findPermanent("Breezekeeper")!!
            val aura = game.findPermanent("Holy Strength")!!
            game.castSpell(1, "Time and Tide").error shouldBe null
            game.resolveStack()
            game.state.getBattlefield().contains(creature) shouldBe false
            game.state.getBattlefield().contains(aura) shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe true

            game.castSpell(1, "Time and Tide").error shouldBe null
            game.resolveStack()
            game.findPermanent("Breezekeeper") shouldBe creature
            game.findPermanent("Holy Strength") shouldBe aura
        }

        test("a face-down creature shows no phasing, so it stays") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Breezekeeper")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInHand(1, "Time and Tide")
                .build()
            val creature = game.findPermanent("Breezekeeper")!!
            game.state = game.state.updateEntity(creature) { it.with(FaceDownComponent) }
            game.castSpell(1, "Time and Tide").error shouldBe null
            game.resolveStack()
            game.state.getBattlefield().contains(creature) shouldBe true
        }
    }
}
