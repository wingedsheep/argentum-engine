package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Arena (TSB #117) — "{3}, {T}: Tap target creature you control and target creature of an opponent's
 * choice they control. Those creatures fight each other."
 */
class ArenaScenarioTest : ScenarioTestBase() {

    init {
        test("the opponent picks one of their creatures, then both creatures tap and fight") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Arena")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val wurm = game.findPermanent("Craw Wurm")!!
            val ability = cardRegistry.getCard("Arena")!!.activatedAbilities.single()

            game.execute(
                ActivateAbility(
                    game.player1Id, game.findPermanent("Arena")!!, ability.id,
                    targets = listOf(ChosenTarget.Permanent(giant))
                )
            ).error shouldBe null

            val question = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            question.playerId shouldBe game.player2Id
            question.legalTargets[0]!!.toSet() shouldBe setOf(bears, wurm)
            game.selectTargets(listOf(wurm)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isOnBattlefield("Craw Wurm") shouldBe true
            game.state.getEntity(wurm)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(game.findPermanent("Arena")!!)!!.has<TappedComponent>() shouldBe true
        }
    }
}
