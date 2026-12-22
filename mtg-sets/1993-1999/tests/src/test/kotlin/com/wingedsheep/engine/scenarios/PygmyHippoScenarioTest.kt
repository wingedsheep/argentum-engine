package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class PygmyHippoScenarioTest : ScenarioTestBase() {
    init {
        test("the defending player chooses how many storage counters to remove") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Pygmy Hippo")
                .withCardOnBattlefield(2, "Bottomless Vault")
                .build()
            val vault = game.findPermanent("Bottomless Vault")!!
            game.state = game.state.updateEntity(vault) {
                it.with(CountersComponent().withAdded(CounterType.STORAGE, 3))
            }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Pygmy Hippo" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null

            val choice = game.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            choice.playerId shouldBe game.player2Id
            choice.options.size shouldBe 4
            val two = choice.options.indexOfFirst { it.endsWith("(X = 2)") }
            game.submitDecision(OptionChosenResponse(choice.id, two)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(vault)!!.get<CountersComponent>()!!.getCount(CounterType.STORAGE) shouldBe 1
            game.state.getEntity(game.player2Id)!!.get<ManaPoolComponent>()!!.total shouldBe 0
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.colorless shouldBe 2
        }

        test("the defender loses mana now and the attacker gets that much colorless next main phase") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Pygmy Hippo")
                .withLandsOnBattlefield(2, "Forest", 2)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Pygmy Hippo" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player2Id)!!.get<ManaPoolComponent>()!!.total shouldBe 0
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.colorless shouldBe 2
        }
    }
}
