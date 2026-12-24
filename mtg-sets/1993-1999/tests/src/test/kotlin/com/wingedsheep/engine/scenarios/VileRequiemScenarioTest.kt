package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class VileRequiemScenarioTest : ScenarioTestBase() {
    init {
        test("the verse counters it had when sacrificed set the number of targets") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Vile Requiem")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Serra Angel")
                .build()
            val requiem = game.findPermanent("Vile Requiem")!!
            game.state = game.state.updateEntity(requiem) { it.with(CountersComponent().withAdded(CounterType.VERSE, 2)) }
            fun activate(vararg names: String) = game.execute(ActivateAbility(
                game.player1Id, requiem, cardRegistry.getCard("Vile Requiem")!!.activatedAbilities[0].id,
                names.map { ChosenTarget.Permanent(game.findPermanent(it)!!) },
            ))
            activate("Grizzly Bears", "Hill Giant", "Serra Angel").error shouldNotBe null
            activate("Grizzly Bears", "Hill Giant").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Vile Requiem") shouldBe false
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Serra Angel") shouldBe true
        }
    }
}
