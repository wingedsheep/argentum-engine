package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.ExtraPhaseKind
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Hellkite Charger (ZEN #131).
 *
 *   Flying, haste
 *   Whenever this creature attacks, you may pay {5}{R}{R}. If you do, untap all attacking creatures
 *   and after this phase, there is an additional combat phase.
 *
 * Covers paying (attackers untap, one extra combat queued), the trigger firing again in that extra
 * combat (no "first time each turn" gate), and declining the payment.
 */
class HellkiteChargerScenarioTest : ScenarioTestBase() {

    private fun queuedPhases(game: TestGame) =
        game.state.getEntity(game.state.activePlayerId!!)?.get<AdditionalPhasesComponent>()?.phases.orEmpty()

    init {
        context("Hellkite Charger") {

            test("paying untaps all attackers and adds a combat in which it triggers again") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Hellkite Charger")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Mountain", 7)
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val charger = game.findPermanent("Hellkite Charger")!!
                val bears = game.findPermanent("Grizzly Bears")!!

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Hellkite Charger" to 2, "Grizzly Bears" to 2)).error shouldBe null
                game.resolveStack()

                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.getPendingDecision().shouldBeInstanceOf<SelectManaSourcesDecision>()
                game.submitManaSourcesAutoPay()
                game.resolveStack()

                withClue("all attacking creatures untap") {
                    game.state.getEntity(charger)!!.has<TappedComponent>() shouldBe false
                    game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
                }
                withClue("exactly one additional combat phase is queued") {
                    queuedPhases(game).size shouldBe 1
                    queuedPhases(game).single().kind shouldBe ExtraPhaseKind.COMBAT
                }

                // The additional combat: it attacks again and the trigger fires again, but the
                // seven Mountains are spent, so the payment can't be made this time.
                game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.state.step shouldBe Step.DECLARE_ATTACKERS
                game.declareAttackers(mapOf("Hellkite Charger" to 2)).error shouldBe null
                game.resolveStack()
                if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(false)
                game.resolveStack()

                withClue("Bob took 5 + 2 in the first combat and 5 more in the second") {
                    game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
                    game.getLifeTotal(2) shouldBe 8
                }
                withClue("unpaid, the second trigger neither untaps nor queues another combat") {
                    game.state.getEntity(charger)!!.has<TappedComponent>() shouldBe true
                    queuedPhases(game).size shouldBe 0
                }
            }

            test("declining the payment leaves attackers tapped and adds no combat") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Hellkite Charger")
                    .withLandsOnBattlefield(1, "Mountain", 7)
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val charger = game.findPermanent("Hellkite Charger")!!

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Hellkite Charger" to 2)).error shouldBe null
                game.resolveStack()

                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.state.getEntity(charger)!!.has<TappedComponent>() shouldBe true
                queuedPhases(game).size shouldBe 0
            }
        }
    }
}
