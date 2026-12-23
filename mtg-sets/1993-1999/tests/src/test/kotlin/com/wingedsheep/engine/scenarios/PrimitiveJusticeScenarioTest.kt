package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.PrimitiveJustice
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PrimitiveJusticeScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(PrimitiveJustice)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("one payment of each kind destroys three distinct artifacts and gains one life") {
        val d = driver()
        val me = d.player1
        val spell = d.putCardInHand(me, "Primitive Justice")
        val artifacts = List(3) { d.putCreatureOnBattlefield(d.player2, "Frogmite") }
        repeat(5) { d.putLandOnBattlefield(me, "Mountain") }
        d.putLandOnBattlefield(me, "Forest")
        val mixed = d.legalActions(me).single {
            val cast = it.action as? CastSpell
            cast?.cardId == spell && cast.declaredCostSlot == ChoiceSlot.ADDITIONAL_COST_PAID &&
                cast.declaredCostTimes == 2 && cast.declaredSecondCostTimes == 1
        }
        mixed.minTargets shouldBe 3
        mixed.targetCount shouldBe 3
        val cast = mixed.action as CastSpell
        val targets = artifacts.map { ChosenTarget.Permanent(it) }
        d.submitExpectFailure(cast.copy(targets = targets.take(2)))
        d.submitExpectFailure(cast.copy(targets = targets, declaredSecondCostTimes = 3))
        d.submitExpectFailure(cast.copy(targets = targets, declaredSecondCostTimes = 2))
        d.submit(cast.copy(targets = targets)).error shouldBe null
        d.bothPass()
        d.getGraveyard(d.player2).containsAll(artifacts) shouldBe true
        d.getLifeTotal(me) shouldBe 21
    }

    test("paying only the printed cost gets one target and no life") {
        val d = driver()
        val me = d.player1
        repeat(2) { d.putLandOnBattlefield(me, "Mountain") }
        val spell = d.putCardInHand(me, "Primitive Justice")
        val artifact = d.putCreatureOnBattlefield(d.player2, "Frogmite")
        d.submit(CastSpell(me, spell, targets = listOf(ChosenTarget.Permanent(artifact)))).error shouldBe null
        d.bothPass()
        d.getGraveyard(d.player2).contains(artifact) shouldBe true
        d.getLifeTotal(me) shouldBe 20
    }
})
