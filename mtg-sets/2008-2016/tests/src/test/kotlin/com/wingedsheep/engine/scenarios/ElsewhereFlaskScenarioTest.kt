package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.ElsewhereFlask
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Elsewhere Flask — "Sacrifice this artifact: Choose a basic land type. Each land you control
 * becomes that type until end of turn."
 *
 * The type is chosen once on resolution and then applied to every land its controller controls,
 * replacing their land types (Rule 305.7) — the opponent's lands are untouched, and the change
 * wears off at end of turn.
 */
class ElsewhereFlaskScenarioTest : FunSpec({

    val abilityId = ElsewhereFlask.activatedAbilities.first().id

    test("each land you control becomes only the chosen type until end of turn") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ElsewhereFlask))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val flask = d.putPermanentOnBattlefield(me, "Elsewhere Flask")
        val mySwamp = d.putLandOnBattlefield(me, "Swamp")
        val myMountain = d.putLandOnBattlefield(me, "Mountain")
        val theirSwamp = d.putLandOnBattlefield(opp, "Swamp")

        d.submit(ActivateAbility(playerId = me, sourceId = flask, abilityId = abilityId))
            .outcome shouldBe Outcome.Done
        withClue("sacrificing the flask is the cost") {
            d.getGraveyardCardNames(me) shouldContain "Elsewhere Flask"
        }

        var guard = 0
        while ((d.stackSize > 0 || d.pendingDecision != null) && guard++ < 20) {
            val decision = d.pendingDecision
            when {
                decision is ChooseOptionDecision -> {
                    decision.playerId shouldBe me
                    d.submitDecision(me, OptionChosenResponse(decision.id, decision.options.indexOf("Island")))
                        .error shouldBe null
                }
                decision != null -> d.autoResolveDecision()
                else -> d.bothPass()
            }
        }

        val projected = d.state.projectedState
        withClue("both of my lands are Islands and nothing else") {
            projected.getSubtypes(mySwamp) shouldBe setOf("Island")
            projected.getSubtypes(myMountain) shouldBe setOf("Island")
        }
        withClue("the opponent's land is not mine, so it keeps its type") {
            projected.getSubtypes(theirSwamp) shouldBe setOf("Swamp")
        }

        d.passPriorityUntil(Step.UPKEEP, opp)
        withClue("the change ends with the turn") {
            d.state.projectedState.getSubtypes(mySwamp) shouldBe setOf("Swamp")
            d.state.projectedState.getSubtypes(myMountain) shouldBe setOf("Mountain")
        }
    }
})
