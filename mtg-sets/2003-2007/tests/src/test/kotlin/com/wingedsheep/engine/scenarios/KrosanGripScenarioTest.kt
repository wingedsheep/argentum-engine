package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.mechanics.SplitSecond
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Krosan Grip — split second; destroy target artifact or enchantment.
 */
class KrosanGripScenarioTest : ScenarioTestBase() {

    private val gnomesAbilityId = cardRegistry.getCard("Bottle Gnomes")!!.activatedAbilities.single().id

    private fun build() = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Krosan Grip")
        .withLandsOnBattlefield(1, "Forest", 3)
        .withCardOnBattlefield(2, "Bottle Gnomes")
        .withCardOnBattlefield(2, "Seal of Cleansing")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardInHand(2, "Giant Growth")
        .withLandsOnBattlefield(2, "Forest", 1)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("destroys an enchantment, but can't target a permanent that is neither type") {
            val game = build()
            game.castSpell(1, "Krosan Grip", game.findPermanent("Hill Giant")!!).error shouldNotBe null
            game.castSpell(1, "Krosan Grip", game.findPermanent("Seal of Cleansing")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Seal of Cleansing") shouldBe true
            game.isOnBattlefield("Bottle Gnomes") shouldBe true
        }

        test("split second: the opponent can't sacrifice the targeted artifact or cast in response") {
            val game = build()
            val gnomes = game.findPermanent("Bottle Gnomes")!!
            game.castSpell(1, "Krosan Grip", gnomes).error shouldBe null
            game.passPriority()
            game.execute(ActivateAbility(game.player2Id, gnomes, gnomesAbilityId)).error shouldBe SplitSecond.REJECTION
            game.castSpell(2, "Giant Growth", gnomes).error shouldBe SplitSecond.REJECTION
            game.resolveStack()
            game.isInGraveyard(2, "Bottle Gnomes") shouldBe true
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
