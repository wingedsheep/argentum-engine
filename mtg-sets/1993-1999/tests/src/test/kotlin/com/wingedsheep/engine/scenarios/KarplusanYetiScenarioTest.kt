package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KarplusanYetiScenarioTest : ScenarioTestBase() {
    init {
        test("a creature with lethal damage still hits the Yeti back") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Karplusan Yeti")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Karplusan Yeti")!!,
                cardRegistry.getCard("Karplusan Yeti")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
            )).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Karplusan Yeti") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }

        test("a Yeti bounced in response still trades damage as it last existed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Karplusan Yeti")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(2, "Unsummon")
                .withLandsOnBattlefield(2, "Island", 1)
                .build()
            val yeti = game.findPermanent("Karplusan Yeti")!!
            game.execute(ActivateAbility(
                game.player1Id, yeti, cardRegistry.getCard("Karplusan Yeti")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
            )).error shouldBe null
            game.passPriority()
            game.castSpell(2, "Unsummon", yeti).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Karplusan Yeti") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
