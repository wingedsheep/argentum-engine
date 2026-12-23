package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AdarkarUnicornScenarioTest : ScenarioTestBase() {
    init {
        test("the two-mana mode pays cumulative upkeep but cannot cast a spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Adarkar Unicorn")
                .withCardOnBattlefield(2, "Blizzard")
                .withCardInHand(2, "Unsummon")
                .inPhase(Phase.ENDING, Step.END)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            val source = game.findPermanent("Adarkar Unicorn")!!
            val ability = cardRegistry.getCard("Adarkar Unicorn")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player2Id, source, ability.id)).error shouldBe null
            (game.castSpell(2, "Unsummon", source).error != null) shouldBe true
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Blizzard") shouldBe true
            game.isOnBattlefield("Adarkar Unicorn") shouldBe true
        }
    }
}
