package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class DrudgeSpellScenarioTest : ScenarioTestBase() {
    init {
        test("exile is paid before resolution and destroying the enchantment sweeps opposing Skeleton tokens too") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Drudge Spell")
                .withCardOnBattlefield(1, "Swamp")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardOnBattlefield(2, "Drudge Skeletons", isToken = true)
                .withCardOnBattlefield(1, "Drudge Skeletons")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            val spell = game.findPermanent("Drudge Spell")!!
            val graveyard = game.state.getGraveyard(game.player1Id)
            game.execute(ActivateAbility(
                game.player1Id, spell, cardRegistry.getCard("Drudge Spell")!!.activatedAbilities.single().id,
                costPayment = AdditionalCostPayment(exiledCards = graveyard)
            )).error shouldBe null
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(1, "Hill Giant") shouldBe true
            game.isOnBattlefield("Skeleton Token") shouldBe false
            game.resolveStack()
            game.isOnBattlefield("Skeleton Token") shouldBe true

            game.castSpell(1, "Disenchant", spell).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Skeleton Token") shouldBe false
            val remaining = game.findPermanents("Drudge Skeletons").single()
            game.state.projectedState.getController(remaining) shouldBe game.player1Id
        }
    }
}
