package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Target creature gains 'whenever this creature deals combat damage to a player, draw a card'
 * until end of turn" (Sygg, Wanderwine Wisdom; Commando Raid): a payoff for this turn's attack
 * connecting, read as [IntentTag.COMBAT_ENHANCEMENT]. The granted draw waits on combat damage, so it
 * is not read as card draw a card-flow window could cash.
 */
class GrantedCombatDamageTriggerReadingAiTest : ScenarioTestBase() {

    private fun tags(name: String) = CardIntentAnalyzer.analyze(cardRegistry.requireCard(name)).tags

    private fun TestGame.putCounters(name: String, count: Int) {
        state = state.updateEntity(findPermanent(name)!!) {
            it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to count)))
        }
    }

    init {
        test("an until-end-of-turn combat-damage trigger grant reads as a combat enhancement") {
            for (name in listOf("Sygg, Wanderwine Wisdom", "Commando Raid")) {
                withClue("$name rewards this turn's attacker for connecting") {
                    tags(name) shouldContain IntentTag.COMBAT_ENHANCEMENT
                }
            }
            withClue("Sygg's draw needs the creature to connect; it is no draw on its own") {
                tags("Sygg, Wanderwine Wisdom") shouldNotContain IntentTag.DRAW
            }
        }

        test("Sygg reads fully") {
            val reading = AiReadingAudit.read(cardRegistry.requireCard("Sygg, Wanderwine Wisdom"))
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }

        test("a granted 'destroy the creature it damages' is a weapon for our own creature") {
            val basilisk = cardRegistry.requireCard("Simic Basilisk")
            val ability = basilisk.script.activatedAbilities.single()
            TargetPolarityAnalyzer.forAbility(basilisk, ability) shouldBe listOf(TargetPolarity.BENEFICIAL)
            CardIntentAnalyzer.analyzeEffect(ability.effect, ability.targetRequirements, source = basilisk).tags shouldContain
                IntentTag.COMBAT_ENHANCEMENT
            AiReadingAudit.audit(basilisk).shouldBeEmpty()
        }

        test("our countered creature gets the destroying trigger, not the opponent's bigger one") {
            val game = scenario().withPlayers().withTurnNumber(6).withActivePlayer(1)
                .withCardOnBattlefield(1, "Simic Basilisk")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(2, "Craw Wurm")
                .build()
                .also { it.putCounters("Simic Basilisk", 3) }
                .also { it.putCounters("Craw Wurm", 1) }
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val basilisk = game.findPermanent("Simic Basilisk")!!
            val activate = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? ActivateAbility)?.sourceId == basilisk }
            val filled = TargetSelection.fillHeuristically(
                game.state, activate, game.player1Id, fillPartialRequirements = true,
                intents = IntentCatalog.of(cardRegistry), polarityFromEffect = true,
            ) as ActivateAbility
            withClue("the holder destroys what it fights, so it belongs on our side") {
                filled.targets shouldBe listOf(ChosenTarget.Permanent(basilisk))
            }
        }
    }
}
