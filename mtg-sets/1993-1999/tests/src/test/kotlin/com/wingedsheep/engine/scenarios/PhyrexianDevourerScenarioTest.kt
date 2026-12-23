package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class PhyrexianDevourerScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(index: Int = 0, targets: List<ChosenTarget> = emptyList(), x: Int? = null) =
        execute(ActivateAbility(
            player1Id, findPermanent("Phyrexian Devourer")!!,
            cardRegistry.getCard("Phyrexian Devourer")!!.script.activatedAbilities[index].id,
            targets, xValue = x
        ))

    init {
        test("exiling pays up front, then the mana value determines counters and the sacrifice threshold") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Phyrexian Devourer")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Grizzly Bears").build()
            val id = game.findPermanent("Phyrexian Devourer")!!
            game.activate().error shouldBe null
            game.isInExile(1, "Hill Giant") shouldBe true
            game.resolveStack()
            game.state.getEntity(id)!!.get<CountersComponent>()!!.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 4
            game.activate().error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Phyrexian Devourer") shouldBe true
        }
    }
}
