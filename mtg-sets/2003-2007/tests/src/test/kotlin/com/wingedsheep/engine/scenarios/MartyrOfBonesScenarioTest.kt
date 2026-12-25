package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class MartyrOfBonesScenarioTest : ScenarioTestBase() {
    init {
        test("two black cards revealed exile up to two cards, all from one graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Martyr of Bones")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInHand(1, "Dark Ritual").withCardInHand(1, "Dark Ritual").withCardInHand(1, "Forest")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Hill Giant").withCardInGraveyard(2, "Shock").withCardInGraveyard(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val martyr = game.findPermanent("Martyr of Bones")!!
            game.execute(ActivateAbility(game.player1Id, martyr, cardRegistry.getCard("Martyr of Bones")!!.script.activatedAbilities[0].id))
                .error shouldBe null

            val reveal = game.getPendingDecision() as SelectCardsDecision
            reveal.options shouldBe game.findCardsInHand(1, "Dark Ritual")
            game.submitDecision(CardsSelectedResponse(reveal.id, reveal.options)).error shouldBe null

            val theirs = game.state.getGraveyard(game.player2Id)
            val mine = game.state.getGraveyard(game.player1Id)
            val targets = game.getPendingDecision() as ChooseTargetsDecision
            targets.targetRequirements.single().maxTargets shouldBe 2
            targets.targetRequirements.single().selectionGroups!!.toSet() shouldBe setOf(mine, theirs)
            game.submitDecision(TargetsResponse(targets.id, mapOf(0 to listOf(mine[0], theirs[0])))).error.shouldNotBeNull()
            game.submitDecision(TargetsResponse(targets.id, mapOf(0 to theirs.take(2)))).error shouldBe null
            game.isInGraveyard(1, "Martyr of Bones") shouldBe true

            game.resolveStack()
            game.state.getGraveyard(game.player2Id) shouldBe theirs.drop(2)
            game.findCardsInHand(1, "Dark Ritual").size shouldBe 2
        }
    }
}
