package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HazduhrTheAbbotScenarioTest : ScenarioTestBase() {
    init {
        fun protect(x: Int): TestGame {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hazduhr the Abbot")
                .withCardOnBattlefield(1, "Wall of Swords")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Lightning Bolt")
                .build()
            val source = game.findPermanent("Hazduhr the Abbot")!!
            val creature = game.findPermanent("Wall of Swords")!!
            val ability = cardRegistry.getCard("Hazduhr the Abbot")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, source, ability.id, listOf(ChosenTarget.Permanent(creature)), xValue = x
            )).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", creature).error shouldBe null
            game.resolveStack()
            return game
        }

        fun TestGame.damage(name: String): Int =
            state.getEntity(findPermanent(name)!!)!!.get<DamageComponent>()?.amount ?: 0

        test("the activated X caps the damage redirected to Hazduhr") {
            val game = protect(2)
            game.damage("Hazduhr the Abbot") shouldBe 2
            game.damage("Wall of Swords") shouldBe 1
        }

        test("zero redirects no damage") {
            val game = protect(0)
            game.damage("Hazduhr the Abbot") shouldBe 0
            game.damage("Wall of Swords") shouldBe 3
        }
    }
}
