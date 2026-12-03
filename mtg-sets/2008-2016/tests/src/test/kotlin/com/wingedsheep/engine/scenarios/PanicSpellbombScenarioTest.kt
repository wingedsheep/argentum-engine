package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.PanicSpellbomb
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Panic Spellbomb (SOM #191, {1}, Artifact).
 *
 *   {T}, Sacrifice this artifact: Target creature can't block this turn.
 *   When this artifact is put into a graveyard from the battlefield, you may pay {R}. If you do,
 *   draw a card.
 */
class PanicSpellbombScenarioTest : ScenarioTestBase() {
    private val abilityId = PanicSpellbomb.activatedAbilities.single().id

    init {
        test("the target can't block this turn, and paying {R} draws a card") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Panic Spellbomb")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            val handBefore = game.handSize(1)
            game.execute(
                ActivateAbility(
                    game.player1Id, game.findPermanent("Panic Spellbomb")!!, abilityId,
                    targets = listOf(ChosenTarget.Permanent(giant))
                )
            ).error shouldBe null
            game.resolveStack()

            withClue("the graveyard trigger offers the may-pay {R}") { game.hasPendingDecision() shouldBe true }
            game.answerYesNo(true)
            game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.handSize(1) shouldBe handBefore + 1
            game.state.projectedState.cantBlock(giant) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            withClue("Hill Giant can't be declared as a blocker") {
                game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldNotBe null
            }
        }
    }
}
