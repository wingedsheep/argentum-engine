package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.ExtraPhaseKind
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Genji Glove (FIN #258): "Whenever equipped creature attacks, if it's the first combat phase of
 * the turn, untap it. After this phase, there is an additional combat phase."
 */
class GenjiGloveScenarioTest : ScenarioTestBase() {

    private fun TestGame.queued(): List<ExtraPhaseKind> =
        state.getEntity(player1Id)?.get<AdditionalPhasesComponent>()?.phases.orEmpty().map { it.kind }

    init {
        // An additional combat phase from somewhere else.
        cardRegistry.register(card("Extra Combat") {
            manaCost = "{0}"
            typeLine = "Instant"
            spell { effect = Effects.AddCombatPhase }
        })

        fun game() = scenario()
            .withPlayers()
            .withCardOnBattlefield(1, "Hill Giant")
            .withCardAttachedTo(1, "Genji Glove", "Hill Giant")
            .withCardOnBattlefield(1, "Craw Wurm")
            .withCardInHand(1, "Extra Combat")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.toSecondCombat() {
            passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        }

        test("attacking in the first combat untaps the creature and adds one combat phase") {
            val game = game()
            val giant = game.findPermanent("Hill Giant")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
            game.resolveStack()
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false
            game.queued() shouldBe listOf(ExtraPhaseKind.COMBAT)

            game.toSecondCombat()
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            withClue("the second attack is outside the first combat phase") {
                game.state.stack.isEmpty() shouldBe true
                game.queued() shouldBe emptyList()
            }
        }

        test("a first attack in a later combat phase doesn't trigger") {
            val game = game()
            val giant = game.findPermanent("Hill Giant")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Craw Wurm" to 2)).error shouldBe null
            game.castSpell(1, "Extra Combat").error shouldBe null
            game.resolveStack()
            game.queued() shouldBe listOf(ExtraPhaseKind.COMBAT)

            game.toSecondCombat()
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            withClue("the equipped creature hadn't attacked yet, but this is the second combat") {
                game.state.stack.isEmpty() shouldBe true
                game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
                game.queued() shouldBe emptyList()
            }
        }
    }
}
