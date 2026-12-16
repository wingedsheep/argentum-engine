package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Nix: "Counter target spell if no mana was spent to cast it."
 *
 * Nix may target any spell; on resolution it counters only one cast for no mana — here Pact of
 * Negation, cast for its {0} mana cost — and leaves a spell that had mana paid for it alone.
 */
class NixScenarioTest : ScenarioTestBase() {

    private fun boltReady(): TestGame = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Lightning Bolt")
        .withCardInHand(1, "Pact of Negation")
        .withCardInHand(1, "Nix")
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withLandsOnBattlefield(1, "Island", 1)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("counters a spell cast for no mana") {
            val game = boltReady()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            val bolt = game.state.stack.last()
            val pact = game.findCardsInHand(1, "Pact of Negation").single()
            game.execute(CastSpell(game.player1Id, pact, listOf(ChosenTarget.Spell(bolt)))).error shouldBe null
            val pactOnStack = game.state.stack.last()
            val nix = game.findCardsInHand(1, "Nix").single()
            game.execute(CastSpell(game.player1Id, nix, listOf(ChosenTarget.Spell(pactOnStack)))).error shouldBe null
            game.resolveStack()

            withClue("Nix countered the free Pact, so the Bolt resolved") {
                game.isInGraveyard(1, "Pact of Negation") shouldBe true
                game.getLifeTotal(2) shouldBe 17
            }
        }

        test("doesn't counter a spell that had mana spent to cast it") {
            val game = boltReady()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            val bolt = game.state.stack.last()
            val nix = game.findCardsInHand(1, "Nix").single()
            game.execute(CastSpell(game.player1Id, nix, listOf(ChosenTarget.Spell(bolt)))).error shouldBe null
            game.resolveStack()

            withClue("{R} was spent on the Bolt, so Nix did nothing and the Bolt resolved") {
                game.isInGraveyard(1, "Nix") shouldBe true
                game.getLifeTotal(2) shouldBe 17
            }
        }
    }
}
