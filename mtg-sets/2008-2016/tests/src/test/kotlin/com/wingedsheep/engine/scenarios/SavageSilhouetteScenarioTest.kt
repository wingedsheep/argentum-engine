package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.zen.cards.SavageSilhouette
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

/**
 * Savage Silhouette (ZEN #181) — {2}{G} Aura. "Enchanted creature gets +2/+2 and has \"{1}{G}: Regenerate this creature.\""
 */
class SavageSilhouetteScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted creature gets +2/+2 and can regenerate itself") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Savage Silhouette", "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Hideous End")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getToughness(bears) shouldBe 4

            val regenerate = SavageSilhouette.staticAbilities
                .filterIsInstance<GrantActivatedAbility>().single().ability.id
            game.execute(ActivateAbility(game.player1Id, bears, regenerate)).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Hideous End", bears).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
