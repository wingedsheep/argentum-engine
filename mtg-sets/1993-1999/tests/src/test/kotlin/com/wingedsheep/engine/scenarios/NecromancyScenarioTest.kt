package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NecromancyScenarioTest : ScenarioTestBase() {
    init {
        test("targets on entry, becomes an Aura and binds the creature's sacrifice to leaving") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Necromancy")
                .withCardInHand(1, "Disenchant")
                .withCardInGraveyard(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            val giant = game.state.getGraveyard(game.player2Id).single()
            game.castSpell(1, "Necromancy").error shouldBe null
            game.resolveStack()
            if (game.state.pendingDecision is ChooseTargetsDecision) {
                game.selectTargets(listOf(giant)).error shouldBe null
                game.resolveStack()
            }

            val aura = game.findPermanent("Necromancy")!!
            game.state.projectedState.hasSubtype(aura, "Aura") shouldBe true
            game.state.getEntity(aura)?.get<AttachedToComponent>()?.targetId shouldBe giant
            game.state.projectedState.getController(giant) shouldBe game.player1Id
            game.castSpell(1, "Disenchant", aura).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }

        test("flashed in on the opponent's turn, it and the creature are gone after cleanup") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Necromancy")
                .withCardInGraveyard(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .build()
            val giant = game.state.getGraveyard(game.player2Id).single()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Necromancy").single(), useFlashSacrifice = true
            )).error shouldBe null
            game.resolveStack()
            if (game.state.pendingDecision is ChooseTargetsDecision) {
                game.selectTargets(listOf(giant)).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.isInGraveyard(1, "Necromancy") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
