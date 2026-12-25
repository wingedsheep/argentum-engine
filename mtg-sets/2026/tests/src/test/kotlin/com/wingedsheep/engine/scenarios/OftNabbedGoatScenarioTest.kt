package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OftNabbedGoatScenarioTest : ScenarioTestBase() {

    init {
        test("an opponent draws and takes the Goat for one mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Oft-Nabbed Goat")
                .withLandsOnBattlefield(1, "Forest", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val goat = game.findPermanent("Oft-Nabbed Goat")!!
            val ability = cardRegistry.getCard("Oft-Nabbed Goat")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, goat, ability.id)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(goat) shouldBe game.player1Id
            game.state.projectedState.getToughness(goat) shouldBe 4
            game.handSize(1) shouldBe 1
        }

        test("the owner draws for the minus counters and other players lose life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Oft-Nabbed Goat")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val subject = game.findPermanent("Oft-Nabbed Goat")!!
            game.state = game.state.updateEntity(subject) {
                it.with(CountersComponent(mapOf(CounterType.MINUS_ONE_MINUS_ONE to 2, CounterType.CHARGE to 1)))
            }
            game.castSpell(1, "Lightning Bolt", subject).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
