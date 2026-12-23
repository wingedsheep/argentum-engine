package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OrcishMineScenarioTest : ScenarioTestBase() {
    init {
        test("tapping the enchanted land removes the last ore and deals damage to its controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Icy Manipulator")
                .withCardInHand(1, "Orcish Mine")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(2, "Island")
                .build()
            val island = game.findPermanent("Island")!!
            game.castSpell(1, "Orcish Mine", island).error shouldBe null
            game.resolveStack()
            val mine = game.findPermanent("Orcish Mine")!!
            val counters = game.state.getEntity(mine)!!.get<CountersComponent>()!!
            counters.getCount(CounterType.ORE) shouldBe 3
            game.state = game.state.updateEntity(mine) { it.with(counters.withRemoved(CounterType.ORE, 2)) }

            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Icy Manipulator")!!,
                cardRegistry.getCard("Icy Manipulator")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(island))
            )).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Island") shouldBe true
            game.isInGraveyard(1, "Orcish Mine") shouldBe true
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 18
        }

        test("only its controller's upkeep removes an ore counter") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Orcish Mine")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Island")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.castSpell(1, "Orcish Mine", game.findPermanent("Island")!!).error shouldBe null
            game.resolveStack()
            val mine = game.findPermanent("Orcish Mine")!!
            fun ore() = game.state.getEntity(mine)!!.get<CountersComponent>()!!.getCount(CounterType.ORE)
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player2Id
            ore() shouldBe 3
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player1Id
            ore() shouldBe 2
        }
    }
}
