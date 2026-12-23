package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GiantOysterScenarioTest : ScenarioTestBase() {
    init {
        for (release in listOf("Burst of Energy", "Unsummon")) {
            test("a draw-step counter is removed when released by $release") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Giant Oyster")
                    .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                    .withCardInLibrary(1, "Forest")
                    .withCardInHand(1, release)
                    .withCardOnBattlefield(1, "Island")
                    .withCardOnBattlefield(1, "Plains")
                    .inPhase(Phase.BEGINNING, Step.UPKEEP)
                    .build()
                val oyster = game.findPermanent("Giant Oyster")!!
                val giant = game.findPermanent("Hill Giant")!!
                game.execute(ActivateAbility(
                    game.player1Id, oyster,
                    cardRegistry.getCard("Giant Oyster")!!.script.activatedAbilities.single().id,
                    targets = listOf(ChosenTarget.Permanent(giant))
                )).error shouldBe null
                game.resolveStack()
                game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
                game.resolveStack()
                game.state.projectedState.getPower(giant) shouldBe 2
                game.castSpell(1, release, oyster).error shouldBe null
                game.resolveStack()
                game.state.projectedState.getPower(giant) shouldBe 3
                game.state.delayedTriggers.none { it.sourceId == oyster } shouldBe true
            }
        }

        test("untapping in response cannot cancel a draw-step trigger already on the stack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Giant Oyster")
                .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                .withCardInLibrary(1, "Forest")
                .withCardInHand(1, "Burst of Energy")
                .withCardOnBattlefield(1, "Plains")
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            val oyster = game.findPermanent("Giant Oyster")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.execute(ActivateAbility(
                game.player1Id, oyster,
                cardRegistry.getCard("Giant Oyster")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(giant))
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.castSpell(1, "Burst of Energy", oyster).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 2
            game.state.delayedTriggers.none { it.sourceId == oyster } shouldBe true
        }

        test("the captive misses its controller's untap step and gains a counter on each of your draw steps") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Giant Oyster")
                .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            val oyster = game.findPermanent("Giant Oyster")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.execute(ActivateAbility(
                game.player1Id, oyster,
                cardRegistry.getCard("Giant Oyster")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(giant))
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.state.projectedState.getPower(giant) shouldBe 2
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player2Id
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
            game.state.projectedState.getPower(giant) shouldBe 2

            game.passUntilPhase(Phase.ENDING, Step.END)
            repeat(10) { if (!game.hasPendingDecision()) game.passPriority() }
            game.selectCards(listOf(oyster)).error shouldBe null
            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 1
        }
    }
}
