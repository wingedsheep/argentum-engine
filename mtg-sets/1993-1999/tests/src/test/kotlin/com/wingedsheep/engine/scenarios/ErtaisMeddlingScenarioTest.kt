package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class ErtaisMeddlingScenarioTest : ScenarioTestBase() {
    init {
        test("a delayed morph returns as a face-up nameless 2/2") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Grinning Demon")
                .withCardInHand(1, "Ertai's Meddling")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInLibrary(2, "Island")
                .build()
            val morph = game.findCardsInHand(1, "Grinning Demon").single()
            val delay = game.findCardsInHand(1, "Ertai's Meddling").single()
            game.execute(CastSpell(game.player1Id, morph, castFaceDown = true)).error shouldBe null
            game.execute(CastSpell(game.player1Id, delay, listOf(ChosenTarget.Spell(morph)), xValue = 1)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.getBattlefield().contains(morph) shouldBe true
            val permanent = game.state.getEntity(morph)!!
            permanent.has<FaceDownComponent>() shouldBe false
            permanent.get<CardComponent>()!!.name shouldBe ""
            game.state.projectedState.getPower(morph) shouldBe 2
            game.state.projectedState.getToughness(morph) shouldBe 2
        }

        test("delays a spell for the full count then restores its original target") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Ertai's Meddling")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            val bolt = game.state.stack.single()
            val delay = game.findCardsInHand(1, "Ertai's Meddling").single()
            fun cast(x: Int) = game.execute(CastSpell(game.player1Id, delay, listOf(ChosenTarget.Spell(bolt)), xValue = x))
            cast(0).error shouldNotBe null
            cast(2).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Lightning Bolt") shouldBe true
            game.getLifeTotal(2) shouldBe 20
            repeat(4) { turn ->
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()
                if (turn < 3) game.getLifeTotal(2) shouldBe 20
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            }
            game.getLifeTotal(2) shouldBe 17
            game.isInGraveyard(1, "Lightning Bolt") shouldBe true
        }
    }
}
