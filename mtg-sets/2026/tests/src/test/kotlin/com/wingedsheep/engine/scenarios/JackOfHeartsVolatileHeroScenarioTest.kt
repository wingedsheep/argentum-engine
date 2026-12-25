package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JackOfHeartsVolatileHeroScenarioTest : ScenarioTestBase() {

    init {
        test("the death trigger uses the powered-up Jack’s last known power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jack of Hearts, Volatile Hero")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Shivan Dragon")
                .withCardInHand(1, "Forest")
                .withCardInHand(2, "Terror")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withLandsOnBattlefield(1, "Mountain", 6)
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val jack = game.findPermanent("Jack of Hearts, Volatile Hero")!!
            val ability = cardRegistry.getCard("Jack of Hearts, Volatile Hero")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, jack, ability.id)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(jack) shouldBe 4
            game.isInGraveyard(1, "Forest") shouldBe true
            game.handSize(1) shouldBe 3
            game.passPriority()
            game.castSpell(2, "Terror", jack).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Shivan Dragon") shouldBe true
        }
    }
}
