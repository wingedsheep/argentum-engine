package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ElderDruidScenarioTest : ScenarioTestBase() {
    init {
        test("the player can decline the tap or untap after choosing a target") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Elder Druid")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardOnBattlefield(2, "Mountain")
                .build()

            val mountain = game.findPermanent("Mountain")!!
            val ability = cardRegistry.getCard("Elder Druid")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Elder Druid")!!, ability.id,
                targets = listOf(ChosenTarget.Permanent(mountain))
            )).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.state.getEntity(mountain)!!.has<TappedComponent>() shouldBe false
        }
    }
}
