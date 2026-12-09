package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Sapseep Forest (SHM #279) — Land — Forest. "This land enters tapped. {G}, {T}: You gain 1 life.
 * Activate only if you control two or more green permanents."
 */
class SapseepForestScenarioTest : ScenarioTestBase() {
    init {
        val abilityId = cardRegistry.getCard("Sapseep Forest")!!.activatedAbilities.first().id

        test("with two green permanents, {G}, {T} gains 1 life") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Sapseep Forest")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val forest = game.findPermanent("Sapseep Forest")!!
            game.execute(
                ActivateAbility(playerId = game.player1Id, sourceId = forest, abilityId = abilityId)
            ).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 21
            game.getLifeTotal(2) shouldBe 20
        }

        test("with only one green permanent the ability can't be activated") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Sapseep Forest")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val forest = game.findPermanent("Sapseep Forest")!!
            withClue("lands are colourless, so the Forests don't count as green permanents") {
                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = forest, abilityId = abilityId)
                ).error shouldNotBe null
            }
            game.getLifeTotal(1) shouldBe 20
        }

        test("it enters tapped and taps for {G} as a Forest") {
            val card = cardRegistry.getCard("Sapseep Forest")!!
            card.typeLine.subtypes.map { it.value } shouldBe listOf("Forest")
            card.script.replacementEffects.size shouldBe 1
        }
    }
}
