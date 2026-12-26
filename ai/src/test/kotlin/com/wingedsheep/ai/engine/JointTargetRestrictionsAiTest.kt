package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.rollout.FastDecisionResponder
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.TargetRequirementInfo
import com.wingedsheep.engine.handlers.actions.decision.DecisionValidators
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * A copied ability must take as many targets as the original had, under the same restrictions on
 * them together. The best targets one at a time can break those, and the engine refuses the answer.
 */
class JointTargetRestrictionsAiTest : FunSpec({

    val registry = CardRegistry().apply { register(TestCards.all) }
    val driver = GameTestDriver()
    driver.registerCards(TestCards.all)
    val (player, opponent, third) = driver.initMultiplayer(decks = List(3) { Deck.of("Island" to 40) })
    driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
    val (giant, otherGiant) = List(2) { driver.putCreatureOnBattlefield(opponent, "Hill Giant") }
    val bears = driver.putCreatureOnBattlefield(third, "Grizzly Bears")

    fun answers(vararg slots: Pair<TargetRequirementInfo, List<EntityId>>) {
        val decision = ChooseTargetsDecision(
            id = "copy", playerId = player, prompt = "Choose new targets",
            context = DecisionContext(phase = DecisionPhase.CASTING),
            targetRequirements = slots.map { it.first },
            legalTargets = slots.associate { (info, legal) -> info.index to legal },
        )
        val state = driver.state
        listOf(
            DecisionResponder(GameSimulator(registry), AIPlayer.defaultEvaluator()).respond(state, decision, player),
            FastDecisionResponder().respond(state, decision, player),
        ).map { DecisionValidators.validate(decision, it, state) } shouldBe listOf(null, null)
    }

    test("leaves the only other target for \"another target\"") {
        answers(
            TargetRequirementInfo(0, "target creature") to listOf(giant, bears),
            TargetRequirementInfo(1, "another target creature", mustDifferFromEarlier = true) to listOf(giant),
        )
    }

    test("picks targets controlled by different players") {
        answers(TargetRequirementInfo(0, "two target creatures", minTargets = 2, maxTargets = 2, differentControllers = true) to
            listOf(giant, otherGiant, bears))
    }

    test("picks targets within the total") {
        answers(TargetRequirementInfo(0, "two target creatures", minTargets = 2, maxTargets = 2,
            totalCap = 4, targetValues = mapOf(giant to 4, otherGiant to 2, bears to 2)) to listOf(giant, otherGiant, bears))
    }
})
