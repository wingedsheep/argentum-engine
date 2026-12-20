package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.mechanics.SplitSecond
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Wipe Away — split second; return target permanent to its owner's hand.
 */
class WipeAwayScenarioTest : ScenarioTestBase() {

    private val gnomesAbilityId = cardRegistry.getCard("Bottle Gnomes")!!.activatedAbilities.single().id

    /** Player 1 owns the Bottle Gnomes; player 2 controls it with Steal Artifact. */
    private fun build() = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Wipe Away")
        .withLandsOnBattlefield(1, "Island", 3)
        .withCardOnBattlefield(1, "Bottle Gnomes")
        .withCardAttachedTo(2, "Steal Artifact", "Bottle Gnomes")
        .withCardInHand(2, "Giant Growth")
        .withLandsOnBattlefield(2, "Forest", 1)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("returns any permanent, such as a land, to its owner's hand") {
            val game = build()
            game.castSpell(1, "Wipe Away", game.findPermanent("Forest")!!).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Forest") shouldBe false
            game.isInHand(2, "Forest") shouldBe true
        }

        test("split second: the opponent can't respond, and a stolen permanent goes to its owner's hand") {
            val game = build()
            val gnomes = game.findPermanent("Bottle Gnomes")!!
            game.state.projectedState.getController(gnomes) shouldBe game.player2Id

            game.castSpell(1, "Wipe Away", gnomes).error shouldBe null
            game.passPriority()
            game.execute(ActivateAbility(game.player2Id, gnomes, gnomesAbilityId)).error shouldBe SplitSecond.REJECTION
            game.castSpell(2, "Giant Growth", gnomes).error shouldBe SplitSecond.REJECTION
            game.resolveStack()

            game.isInHand(1, "Bottle Gnomes") shouldBe true
            game.isInHand(2, "Bottle Gnomes") shouldBe false
            game.isInGraveyard(2, "Steal Artifact") shouldBe true
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
