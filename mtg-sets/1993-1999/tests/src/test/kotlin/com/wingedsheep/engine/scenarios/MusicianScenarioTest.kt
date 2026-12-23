package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MusicianScenarioTest : ScenarioTestBase() {
    init {
        test("two music counters grant a single upkeep obligation for two mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Musician")
                .withCardOnBattlefield(1, "Musician")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 1)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Musician")!!.script.activatedAbilities.single()
            for (musician in game.findAllPermanents("Musician")) {
                game.execute(ActivateAbility(
                    game.player1Id, musician, ability.id, targets = listOf(ChosenTarget.Permanent(bears))
                )).error shouldBe null
                game.resolveStack()
            }
            game.state.getEntity(bears)!!.get<CountersComponent>()!!.getCount(CounterType.MUSIC) shouldBe 2
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
