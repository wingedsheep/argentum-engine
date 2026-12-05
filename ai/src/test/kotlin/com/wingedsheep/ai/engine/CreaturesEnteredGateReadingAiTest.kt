package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.one.cards.MalcatorPurityOverseer
import com.wingedsheep.mtg.sets.definitions.pip.cards.DiamondCity
import com.wingedsheep.mtg.sets.definitions.wwk.cards.PermafrostTrap
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * The filtered entry-log count (`DynamicAmount.PermanentsEnteredUnderControlThisTurn`) as a payoff
 * gate: "activate only if two or more creatures entered the battlefield under your control this
 * turn" (Diamond City) is dead until the deck's creatures arrive, so it rewards the creatures-enter
 * axis. An artifact gate (Malcator, Purity Overseer) and an opponent's entries (Permafrost Trap's
 * trap condition) don't.
 */
class CreaturesEnteredGateReadingAiTest : FunSpec({

    test("an ability gated on our creatures entering rewards the creatures-enter axis") {
        SynergyAxes.of(DiamondCity).rewards shouldContain SynergyAxis.CREATURES_ENTER
    }

    test("an artifact-entry gate and an opponent's creature entering are no creatures-enter payoff") {
        SynergyAxes.of(MalcatorPurityOverseer).rewards shouldNotContain SynergyAxis.CREATURES_ENTER
        SynergyAxes.of(PermafrostTrap).rewards shouldNotContain SynergyAxis.CREATURES_ENTER
    }
})
