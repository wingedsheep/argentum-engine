package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Witch's Mist — Finishes off a creature that was dealt damage this turn, and nothing else. */
class WitchsMistScenarioTest : ScenarioTestBase() {

    init {
        test("only the damaged creature is a legal target") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Witch's Mist")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Shock")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val mist = game.findPermanent("Witch's Mist")!!
            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Witch's Mist")!!.activatedAbilities.single().id
            fun destroy(target: EntityId) = game.execute(
                ActivateAbility(game.player1Id, mist, ability, listOf(ChosenTarget.Permanent(target)))
            )

            destroy(giant).error shouldNotBe null
            game.castSpell(1, "Shock", giant).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe true
            destroy(bears).error shouldNotBe null
            destroy(giant).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
