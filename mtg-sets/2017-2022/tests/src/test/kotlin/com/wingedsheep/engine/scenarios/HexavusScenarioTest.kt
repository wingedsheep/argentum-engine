package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.brc.cards.Hexavus
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HexavusScenarioTest : ScenarioTestBase() {
    init {
        test("six counters on entry can pay to put a flying counter on another creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Hexavus")
                .withLandsOnBattlefield(1, "Island", 7)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Hexavus").error shouldBe null
            game.resolveStack()
            val hexavus = game.findPermanent("Hexavus")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(hexavus) shouldBe 6
            val target = ChosenTarget.Permanent(bears)
            game.execute(ActivateAbility(game.player1Id, hexavus, Hexavus.activatedAbilities.first().id, listOf(target))).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(hexavus) shouldBe 5
            game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
        }
    }
}
