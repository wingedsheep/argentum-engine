package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.VectisDominator
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Vectis Dominator (Alara Reborn #84) — "{T}: Tap target creature unless its controller pays 2 life."
 *
 * The choice belongs to the targeted creature's controller, not the Dominator's: they are the one
 * asked, they pay the life, and a player below 2 life can't pay, so the creature is just tapped.
 */
class VectisDominatorScenarioTest : FunSpec({

    data class Setup(val d: GameTestDriver, val me: EntityId, val opp: EntityId, val dominator: EntityId, val courser: EntityId)

    fun setUp(): Setup {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + VectisDominator)
            initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        }
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val dominator = d.putCreatureOnBattlefield(me, "Vectis Dominator")
        d.removeSummoningSickness(dominator)
        val courser = d.putCreatureOnBattlefield(opp, "Centaur Courser")
        return Setup(d, me, opp, dominator, courser)
    }

    fun Setup.activate() {
        d.submitSuccess(
            ActivateAbility(me, dominator, VectisDominator.activatedAbilities.first().id,
                targets = listOf(ChosenTarget.Permanent(courser)))
        )
        d.bothPass()
    }

    test("the creature's controller pays 2 life to keep it untapped") {
        val s = setUp()
        s.activate()
        val decision = s.d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        decision.playerId shouldBe s.opp
        s.d.submitYesNo(s.opp, true)

        s.d.getLifeTotal(s.opp) shouldBe 18
        s.d.getLifeTotal(s.me) shouldBe 20
        s.d.isTapped(s.courser) shouldBe false
    }

    test("declining taps the creature and costs no life") {
        val s = setUp()
        s.activate()
        s.d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe s.opp
        s.d.submitYesNo(s.opp, false)

        s.d.getLifeTotal(s.opp) shouldBe 20
        s.d.isTapped(s.courser) shouldBe true
    }

    test("a controller at 1 life can't pay, so the creature is tapped without a choice") {
        val s = setUp()
        s.d.setLifeTotal(s.opp, 1)
        s.activate()

        (s.d.pendingDecision is YesNoDecision) shouldBe false
        s.d.getLifeTotal(s.opp) shouldBe 1
        s.d.isTapped(s.courser) shouldBe true
    }
})
