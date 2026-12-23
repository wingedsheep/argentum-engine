package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class TornadoScenarioTest : ScenarioTestBase() {
    init {
        fun board(life: Int, velocity: Int): TestGame {
            val game = scenario().withPlayers().withLifeTotal(1, life)
                .withCardOnBattlefield(1, "Tornado")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Swamp")
                .build()
            val source = game.findPermanent("Tornado")!!
            game.state = game.state.updateEntity(source) {
                it.with(CountersComponent(mapOf(CounterType.VELOCITY to velocity, CounterType.AGE to 1)))
            }
            return game
        }

        fun TestGame.activate(target: String) = execute(ActivateAbility(
            player1Id, findPermanent("Tornado")!!, cardRegistry.getCard("Tornado")!!.script.activatedAbilities.single().id,
            listOf(ChosenTarget.Permanent(findPermanent(target)!!))
        ))

        test("life cost counts only velocity counters and is paid before a counter is added") {
            val game = board(20, 2)
            game.activate("Island").error shouldBe null
            game.getLifeTotal(1) shouldBe 14
            game.resolveStack()
            game.findPermanent("Island") shouldBe null
            val source = game.findPermanent("Tornado")!!
            game.state.getEntity(source)!!.get<CountersComponent>()!!.getCount(CounterType.VELOCITY) shouldBe 3
            game.activate("Swamp").error shouldNotBe null
            game.getLifeTotal(1) shouldBe 14
        }

        test("no velocity counters costs no life and an unaffordable price is rejected") {
            val first = board(1, 0)
            first.activate("Island").error shouldBe null
            first.getLifeTotal(1) shouldBe 1
            val costly = board(5, 2)
            costly.activate("Island").error shouldNotBe null
            costly.getLifeTotal(1) shouldBe 5
        }
    }
}
