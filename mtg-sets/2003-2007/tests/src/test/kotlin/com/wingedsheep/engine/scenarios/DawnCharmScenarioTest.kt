package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Dawn Charm (PLC #4) — third mode: "Counter target spell that targets you."
 *
 * Per the ruling, the mode can target a spell with several targets as long as one of them is you.
 * A spell aimed only at your creature, or only at another player, isn't a legal target.
 */
class DawnCharmScenarioTest : ScenarioTestBase() {

    private fun TestGame.stackObject(name: String): EntityId =
        state.stack.first { state.getEntity(it)?.get<CardComponent>()?.name == name }

    private fun TestGame.cardInHand(playerId: EntityId, name: String): EntityId =
        state.getHand(playerId).first { state.getEntity(it)?.get<CardComponent>()?.name == name }

    /** Player 2 passes priority, then player 1 casts Dawn Charm's counter mode at [spellName]. */
    private fun TestGame.charmCounters(spellName: String): ExecutionResult {
        passPriority().error shouldBe null
        val targets = listOf(ChosenTarget.Spell(stackObject(spellName)))
        return execute(
            CastSpell(
                player1Id,
                cardInHand(player1Id, "Dawn Charm"),
                targets,
                chosenModes = listOf(2),
                modeTargetsOrdered = listOf(targets),
            )
        )
    }

    private fun game(opponentSpell: String) = scenario()
        .withPlayers("Charmer", "Opponent")
        .withCardInHand(1, "Dawn Charm")
        .withLandsOnBattlefield(1, "Plains", 2)
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardInHand(2, opponentSpell)
        .withLandsOnBattlefield(2, "Mountain", 3)
        .withActivePlayer(2)
        .withPriorityPlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("counters a spell that targets you and a creature") {
            val game = game("Hungry Flames")
            val flames = game.execute(
                CastSpell(
                    game.player2Id,
                    game.cardInHand(game.player2Id, "Hungry Flames"),
                    listOf(
                        ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!),
                        ChosenTarget.Player(game.player1Id),
                    ),
                )
            )
            withClue("Hungry Flames should be cast: ${flames.error}") { flames.error shouldBe null }

            val charm = game.charmCounters("Hungry Flames")
            withClue("Dawn Charm should be cast: ${charm.error}") { charm.error shouldBe null }
            game.resolveStack()

            withClue("Hungry Flames was countered, so it dealt no damage") {
                game.isInGraveyard(2, "Hungry Flames") shouldBe true
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.getLifeTotal(1) shouldBe 20
            }
        }

        test("counters a spell that targets only you") {
            val game = game("Shock")
            game.castSpellTargetingPlayer(2, "Shock", 1).error shouldBe null

            val charm = game.charmCounters("Shock")
            withClue("Dawn Charm should be cast: ${charm.error}") { charm.error shouldBe null }
            game.resolveStack()

            game.isInGraveyard(2, "Shock") shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }

        test("can't target a spell that targets only a creature you control") {
            val game = game("Shock")
            game.castSpell(2, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null

            game.charmCounters("Shock").error shouldNotBe null
            game.isInHand(1, "Dawn Charm") shouldBe true
        }

        test("can't target a spell that targets only the opponent") {
            val game = game("Shock")
            game.castSpellTargetingPlayer(2, "Shock", 2).error shouldBe null

            game.charmCounters("Shock").error shouldNotBe null
            game.isInHand(1, "Dawn Charm") shouldBe true
        }
    }
}
