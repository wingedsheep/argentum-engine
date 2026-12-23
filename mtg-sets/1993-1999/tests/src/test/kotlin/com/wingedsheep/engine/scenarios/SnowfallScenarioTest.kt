package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.mechanics.mana.IntrinsicManaAbilities
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import io.kotest.matchers.shouldBe

class SnowfallScenarioTest : ScenarioTestBase() {
    init {
        for ((land, maximum) in listOf("Island" to 1, "Snow-Covered Island" to 2)) {
            test("$land grants its controller up to $maximum extra blue mana for cumulative upkeep only") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(2, "Snowfall")
                    .withCardOnBattlefield(1, land)
                    .withCardInHand(1, "Counterspell")
                    .build()
                val island = game.findPermanent(land)!!
                val ability = IntrinsicManaAbilities.forEntity(game.state, game.state.projectedState, island).first()
                game.execute(ActivateAbility(game.player1Id, island, ability.id)).error shouldBe null
                val decision = game.getPendingDecision() as ChooseNumberDecision
                decision.playerId shouldBe game.player1Id
                decision.minValue shouldBe 0
                decision.maxValue shouldBe maximum
                game.chooseNumber(maximum).error shouldBe null
                game.state.stack.size shouldBe 0
                val pool = game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!
                pool.blue shouldBe 1
                pool.restrictedMana.size shouldBe maximum
                pool.restrictedMana.all { it.restriction == ManaRestriction.CumulativeUpkeepOnly } shouldBe true
            }
        }
    }
}
