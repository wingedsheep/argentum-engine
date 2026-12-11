package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Scenario tests for Story Circle (MMQ #51).
 *
 * {1}{W}{W} Enchantment
 * "As this enchantment enters, choose a color.
 *  {W}: The next time a source of your choice of the chosen color would deal damage to you this
 *  turn, prevent that damage."
 *
 * The colour is chosen as the enchantment enters, not when the ability resolves, so the shield's
 * source choice must read the colour stamped on the permanent: only sources of that colour are
 * offered, and only the chosen one's damage is prevented.
 */
class StoryCircleScenarioTest : ScenarioTestBase() {

    init {
        context("Story Circle") {

            test("offers only sources of the colour chosen as it entered and prevents the chosen one's damage") {
                val game = scenario()
                    .withPlayers("Defender", "Attacker")
                    .withCardInHand(1, "Story Circle")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Story Circle").error shouldBe null
                game.resolveStack()
                val colorDecision = game.getPendingDecision()
                colorDecision.shouldBeInstanceOf<ChooseColorDecision>()
                game.submitDecision(ColorChosenResponse(colorDecision.id, Color.RED))
                game.resolveStack()

                // Round to the opponent's combat; they swing with both creatures.
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.state.activePlayerId shouldBe game.player2Id
                game.declareAttackers(mapOf("Hill Giant" to 1, "Grizzly Bears" to 1)).error shouldBe null
                game.passPriority()

                val circle = game.findPermanent("Story Circle")!!
                val abilityId = cardRegistry.getCard("Story Circle")!!.script.activatedAbilities[0].id
                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = circle, abilityId = abilityId)
                ).error shouldBe null
                game.resolveStack()

                val decision = game.state.pendingDecision
                decision.shouldNotBeNull()
                decision.shouldBeInstanceOf<SelectCardsDecision>()
                val giant = game.findPermanent("Hill Giant")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                withClue("only red sources are offered — the colour chosen as Story Circle entered") {
                    decision.options shouldContain giant
                    decision.options shouldNotContain bears
                }
                game.submitDecision(CardsSelectedResponse(decision.id, listOf(giant)))

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareNoBlockers()
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("Hill Giant's 3 prevented; Grizzly Bears' 2 still dealt → 18") {
                    game.getLifeTotal(1) shouldBe 18
                }
            }
        }
    }
}
