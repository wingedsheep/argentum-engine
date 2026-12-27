package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DamageSourceAndMeasuredPlayerPolarityAiTest : ScenarioTestBase() {
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("doubling a permanent's outgoing damage favors our creature over an opposing copy") {
            intents.spellTargetPolarities("Overblaze") shouldBe listOf(TargetPolarity.BENEFICIAL)
            val game = scenario()
                .withPlayers()
                .withTurnNumber(6)
                .withActivePlayer(1)
                .withCardInHand(1, "Overblaze")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Craw Wurm")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val cast = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { it.action is CastSpell }
            val filled = TargetSelection.fillHeuristically(
                game.state, cast, game.player1Id, fillPartialRequirements = true,
                intents = intents, polarityFromEffect = true
            ) as CastSpell
            val target = (filled.targets.single() as ChosenTarget.Permanent).entityId
            target shouldBe game.findPermanents("Craw Wurm").single {
                TargetSelection.isOurs(game.state, it, game.player1Id)
            }
        }

        test("both branches of the caster's choice harm the targeted player") {
            intents.spellTargetPolarities("Choice of Damnations") shouldBe listOf(TargetPolarity.HARMFUL)
        }

        test("a hand counted to remove counters from the source only sizes the effect") {
            val trigger = cardRegistry.requireCard("Descendant of Masumaro").script.triggeredAbilities.single()
            TargetPolarityAnalyzer.forRequirements(
                trigger.effect, listOfNotNull(trigger.targetRequirement) + trigger.additionalTargetRequirements
            ) shouldBe listOf(TargetPolarity.FLEXIBLE)
        }
    }
}
