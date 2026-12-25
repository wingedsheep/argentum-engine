package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VulpineHarvesterScenarioTest : ScenarioTestBase() {

    init {
        test("a removed attacker counts with its final power and can return a more expensive artifact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Vulpine Harvester")
                .withCardOnBattlefield(1, "Phyrexian Walker")
                .withCardInGraveyard(1, "Solemn Simulacrum")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val walker = game.findPermanent("Phyrexian Walker")!!
            val artifact = game.findCardsInGraveyard(1, "Solemn Simulacrum").single()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Vulpine Harvester" to 2, "Phyrexian Walker" to 2)).error shouldBe null
            if (game.hasPendingDecision()) game.selectTargets(listOf(artifact)).error shouldBe null
            game.castSpell(1, "Giant Growth", walker).error shouldBe null
            game.passPriority()
            game.passPriority()
            game.state.projectedState.getPower(walker) shouldBe 3
            game.castSpell(1, "Unsummon", walker).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Phyrexian Walker") shouldBe true
            game.isOnBattlefield("Solemn Simulacrum") shouldBe true
        }
    }
}
