package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.WheelOfSunAndMoon
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Wheel of Sun and Moon (SHM #243) — {G/W}{G/W} Enchantment — Aura.
 *
 * "Enchant player. If a card would be put into enchanted player's graveyard from anywhere, instead
 * that card is revealed and put on the bottom of that player's library."
 *
 * The redirect is scoped to the cards the *enchanted* player owns — not the Aura's controller's —
 * and catches cards leaving the stack as well as the battlefield.
 */
class WheelOfSunAndMoonScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(listOf(WheelOfSunAndMoon))

        /** Player 1 controls the Wheel, attached to [enchanted]. */
        fun wheel(enchanted: Int, active: Int): TestGame {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Wheel of Sun and Moon")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardInHand(active, "Lightning Bolt")
                .withLandsOnBattlefield(active, "Mountain", 1)
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(active)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val aura = game.findPermanent("Wheel of Sun and Moon")!!
            val host = if (enchanted == 1) game.player1Id else game.player2Id
            game.state = game.state.updateEntity(aura) { it.with(AttachedToComponent(host)) }
            return game
        }

        test("cast on a player, it enchants that player") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Wheel of Sun and Moon")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Wheel of Sun and Moon", 2).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            val aura = game.findPermanent("Wheel of Sun and Moon")!!
            game.state.getEntity(aura)?.get<AttachedToComponent>()?.targetId shouldBe game.player2Id
        }

        test("a creature the enchanted player owns goes to the bottom of their library instead of dying") {
            val game = wheel(enchanted = 2, active = 1)
            val lions = game.findPermanent("Savannah Lions")!!

            game.castSpell(1, "Lightning Bolt", lions).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.findCardsInGraveyard(2, "Savannah Lions").shouldBeEmpty()
            game.state.getLibrary(game.player2Id).last() shouldBe lions
            game.state.getLibrary(game.player2Id).size shouldBe 3
            // The Bolt is the Wheel controller's own card: it goes to their graveyard as usual.
            game.findCardsInGraveyard(1, "Lightning Bolt").size shouldBe 1
        }

        test("a resolved spell the enchanted player owns goes to the bottom of their library") {
            val game = wheel(enchanted = 2, active = 2)

            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 17
            game.findCardsInGraveyard(2, "Lightning Bolt").shouldBeEmpty()
            val bolt = game.findCardsInLibrary(2, "Lightning Bolt").single()
            game.state.getLibrary(game.player2Id).last() shouldBe bolt
        }

        test("cards of a player it doesn't enchant go to the graveyard as usual") {
            val game = wheel(enchanted = 1, active = 1)
            val lions = game.findPermanent("Savannah Lions")!!

            game.castSpell(1, "Lightning Bolt", lions).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.findCardsInGraveyard(2, "Savannah Lions") shouldContain lions
            // The Bolt is the enchanted player's own card: it is put on the bottom of their library.
            game.findCardsInGraveyard(1, "Lightning Bolt").shouldBeEmpty()
            game.findCardsInLibrary(1, "Lightning Bolt").size shouldBe 1
        }
    }
}
