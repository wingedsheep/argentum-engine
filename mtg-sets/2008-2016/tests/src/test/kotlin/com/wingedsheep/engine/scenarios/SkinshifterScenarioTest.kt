package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.m12.cards.Skinshifter
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Skinshifter: "{G}: Choose one. Activate only once each turn." Each mode *replaces* the creature
 * types (it becomes only a Rhino / Bird / Plant, no longer a Human Shaman) and sets base P/T.
 */
class SkinshifterScenarioTest : ScenarioTestBase() {

    private val abilityId = Skinshifter.activatedAbilities.single().id

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Skinshifter", summoningSickness = false)
        .withLandsOnBattlefield(1, "Forest", 2)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun activate(game: TestGame, modeIndex: Int) {
        val shifter = game.findPermanent("Skinshifter")!!
        val act = game.execute(ActivateAbility(game.player1Id, shifter, abilityId))
        withClue("Activation should succeed: ${act.error}") { act.error shouldBe null }
        val mode = game.state.pendingDecision as? ChooseOptionDecision
            ?: error("expected a mode choice; got ${game.state.pendingDecision}")
        withClue("Choose one — three modes") { mode.options.size shouldBe 3 }
        game.submitDecision(OptionChosenResponse(mode.id, optionIndex = modeIndex))
        game.resolveStack()
    }

    init {
        context("Skinshifter") {

            test("Rhino mode: only a Rhino, base 4/4 with trample; a second activation this turn is refused") {
                val game = board()
                val shifter = game.findPermanent("Skinshifter")!!
                activate(game, 0)

                val projected = game.state.projectedState
                withClue("Base P/T set to 4/4") {
                    projected.getPower(shifter) shouldBe 4
                    projected.getToughness(shifter) shouldBe 4
                }
                projected.hasKeyword(shifter, Keyword.TRAMPLE) shouldBe true
                withClue("Creature types are replaced, not added to") {
                    projected.getSubtypes(shifter) shouldBe setOf("Rhino")
                }
                projected.isCreature(shifter) shouldBe true

                game.execute(ActivateAbility(game.player1Id, shifter, abilityId)).error shouldBe
                    "This ability can only be activated once each turn"
            }

            test("Plant mode: only a Plant, base 0/8, and it reverts at end of turn") {
                val game = board()
                val shifter = game.findPermanent("Skinshifter")!!
                activate(game, 2)

                val projected = game.state.projectedState
                projected.getPower(shifter) shouldBe 0
                projected.getToughness(shifter) shouldBe 8
                projected.getSubtypes(shifter) shouldBe setOf("Plant")

                // The next turn's upkeep: "until end of turn" has worn off in cleanup.
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                val after = game.state.projectedState
                after.getPower(shifter) shouldBe 1
                after.getToughness(shifter) shouldBe 1
                after.getSubtypes(shifter) shouldBe setOf("Human", "Shaman")
            }
        }
    }
}
