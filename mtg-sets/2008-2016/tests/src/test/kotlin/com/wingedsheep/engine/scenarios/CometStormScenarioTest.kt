package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Comet Storm (WWK #76) — {X}{R}{R} Instant, multikicker {1}. "Choose any target, then choose
 * another target for each time this spell was kicked. Comet Storm deals X damage to each of them."
 *
 * The kick count is announced with X, before targets, so it sets how many targets the cast takes.
 */
class CometStormScenarioTest : FunSpec({

    fun setup(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all)
        it.initMirrorMatch(Deck.of("Mountain" to 40))
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("kicked once with X=2: a creature and the opponent each take 2") {
        val d = setup()
        val player = d.activePlayer!!
        val opponent = d.getOpponent(player)
        repeat(5) { d.putLandOnBattlefield(player, "Mountain") }
        val bears = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        val storm = d.putCardInHand(player, "Comet Storm")

        val kickedOnce = d.legalActions(player).single {
            val cast = it.action as? CastSpell
            cast?.cardId == storm && cast.declaredCostSlot == ChoiceSlot.KICKED && cast.declaredCostTimes == 1
        }
        kickedOnce.minTargets shouldBe 2
        kickedOnce.targetCount shouldBe 2

        d.submit(
            CastSpell(
                player, storm,
                targets = listOf(ChosenTarget.Permanent(bears), ChosenTarget.Player(opponent)),
                xValue = 2,
                declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 1,
            )
        ).outcome shouldBe Outcome.Done
        d.bothPass()

        d.getLifeTotal(opponent) shouldBe 18
        d.getGraveyard(opponent).contains(bears) shouldBe true
    }

    test("unkicked: exactly one target") {
        val d = setup()
        val player = d.activePlayer!!
        val opponent = d.getOpponent(player)
        repeat(5) { d.putLandOnBattlefield(player, "Mountain") }
        val bears = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        val storm = d.putCardInHand(player, "Comet Storm")

        d.submitExpectFailure(
            CastSpell(player, storm, targets = listOf(ChosenTarget.Permanent(bears), ChosenTarget.Player(opponent)), xValue = 3)
        )
        d.submit(CastSpell(player, storm, targets = listOf(ChosenTarget.Player(opponent)), xValue = 3))
            .outcome shouldBe Outcome.Done
        d.bothPass()

        d.getLifeTotal(opponent) shouldBe 17
        d.getPermanents(opponent).contains(bears) shouldBe true
    }
})
