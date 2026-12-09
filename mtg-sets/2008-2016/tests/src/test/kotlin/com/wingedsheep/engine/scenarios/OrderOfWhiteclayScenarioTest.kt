package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.OrderOfWhiteclay
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Order of Whiteclay (SHM #16) — {1}{W}{W} Creature — Kithkin Cleric 1/4.
 * "{1}{W}{W}, {Q}: Return target creature card with mana value 3 or less from your graveyard to the
 * battlefield."
 */
class OrderOfWhiteclayScenarioTest : ScenarioTestBase() {

    private val abilityId = OrderOfWhiteclay.activatedAbilities.first().id

    init {
        fun activate(game: TestGame, cardName: String) = game.execute(
            ActivateAbility(
                playerId = game.player1Id,
                sourceId = game.findPermanent("Order of Whiteclay")!!,
                abilityId = abilityId,
                targets = listOf(
                    ChosenTarget.Card(game.findCardsInGraveyard(1, cardName).single(), game.player1Id, Zone.GRAVEYARD)
                ),
            )
        )

        test("while tapped, {1}{W}{W}, {Q} returns a small creature card and untaps the Order") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Order of Whiteclay", tapped = true)
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            activate(game, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.state.getEntity(game.findPermanent("Order of Whiteclay")!!)
                ?.get<TappedComponent>() shouldBe null
        }

        test("the {Q} cost can't be paid while the Order is untapped") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Order of Whiteclay")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            activate(game, "Grizzly Bears").error shouldNotBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("a creature card with mana value 4 or more is not a legal target") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Order of Whiteclay", tapped = true)
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInGraveyard(1, "Serra Angel")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            withClue("Serra Angel has mana value 5") {
                activate(game, "Serra Angel").error shouldNotBe null
            }
            game.isInGraveyard(1, "Serra Angel") shouldBe true
        }
    }
}
