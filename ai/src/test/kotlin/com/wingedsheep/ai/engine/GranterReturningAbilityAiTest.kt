package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Equipped creature has '{T}, Unattach Razor Boomerang: It deals 1 damage to any target. Return
 * Razor Boomerang to its owner's hand.'" (Razor Boomerang, Trusty Boomerang's tap): the closing
 * "return [the Equipment] to its owner's hand" is the ability's own price — the Equipment comes home
 * to be cast again — not harm to the creature holding the ability. Read as harm, it left the grant
 * UNKNOWN and the card with no intent at all ("abilities not recognised").
 */
class GranterReturningAbilityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")

    private fun grantOf(name: String) =
        card(name).script.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability

    init {
        test("returning the granter to hand doesn't sway who the granted ability serves") {
            for (name in listOf("Razor Boomerang", "Trusty Boomerang")) {
                withClue(name) {
                    TargetPolarityAnalyzer.grantedActivatedPolarity(grantOf(name)) shouldBe TargetPolarity.BENEFICIAL
                }
            }
            CardIntentAnalyzer.analyze(card("Razor Boomerang")).tags shouldContain IntentTag.REMOVAL
        }

        test("the AI throws the Boomerang at the opponent for the last point of life") {
            val result = runner.run(
                AiPuzzle(
                    id = "razor-boomerang-lethal-ping", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "Ping the opponent at 1 life with the granted Boomerang ability",
                    aiSeat = 1,
                    position = { s ->
                        s.withPlayers().withActivePlayer(2)
                            .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                            .withCardAttachedTo(1, "Razor Boomerang", "Grizzly Bears")
                            .withLifeTotal(2, 1)
                            .build().also { it.advanceToPriority(1, Step.END) }
                    },
                    check = {
                        shouldActivate("Grizzly Bears")
                        shouldTargetOpponentFace()
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
