package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Tideforce Elemental (WWK #41) — {2}{U} Creature — Elemental, 2/1.
 *
 *   {U}, {T}: You may tap or untap another target creature.
 *   Landfall — Whenever a land you control enters, you may untap this creature.
 *
 * Proves: the ability taps or untaps another creature by the mode chosen on resolution, it can't
 * target Tideforce itself, and landfall untaps it.
 */
class TideforceElementalScenarioTest : ScenarioTestBase() {

    private val abilityId
        get() = cardRegistry.getCard("Tideforce Elemental")!!.script.activatedAbilities[0].id

    private fun TestGame.isTapped(id: EntityId): Boolean =
        state.getEntity(id)?.get<TappedComponent>() != null

    private fun TestGame.chooseOption(prefix: String) {
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        val index = decision.options.indexOfFirst { it.startsWith(prefix) }
        check(index >= 0) { "$prefix not offered; options=${decision.options}" }
        submitDecision(OptionChosenResponse(decision.id, optionIndex = index)).error shouldBe null
    }

    private fun TestGame.activateOn(target: EntityId) =
        execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent("Tideforce Elemental")!!,
                abilityId = abilityId,
                targets = listOf(ChosenTarget.Permanent(target)),
            )
        )

    private fun base() = scenario()
        .withPlayers("Player1", "Player2")
        .withLandsOnBattlefield(1, "Island", 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("taps another target creature") {
            val game = base()
                .withCardOnBattlefield(1, "Tideforce Elemental")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.activateOn(bears).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.answerYesNo(true)
            game.chooseOption("Tap")
            game.resolveStack()

            game.isTapped(bears) shouldBe true
            game.isTapped(game.findPermanent("Tideforce Elemental")!!) shouldBe true
        }

        test("untaps another target creature") {
            val game = base()
                .withCardOnBattlefield(1, "Tideforce Elemental")
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.activateOn(bears).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.answerYesNo(true)
            game.chooseOption("Untap")
            game.resolveStack()

            game.isTapped(bears) shouldBe false
        }

        test("cannot target itself") {
            val game = base().withCardOnBattlefield(1, "Tideforce Elemental").build()
            withClue("\"another target creature\" excludes Tideforce") {
                game.activateOn(game.findPermanent("Tideforce Elemental")!!).error shouldNotBe null
            }
        }

        test("landfall untaps it") {
            val game = base()
                .withCardOnBattlefield(1, "Tideforce Elemental", tapped = true)
                .withCardInHand(1, "Forest")
                .build()
            val tideforce = game.findPermanent("Tideforce Elemental")!!

            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Forest").first())).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isTapped(tideforce) shouldBe false
        }
    }
}
