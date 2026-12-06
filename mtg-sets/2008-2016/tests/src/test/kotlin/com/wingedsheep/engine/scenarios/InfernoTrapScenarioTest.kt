package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.AlternativeCostType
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
 * Inferno Trap (ZEN #133) — "If you've been dealt damage by two or more creatures this turn, you may
 * pay {R} rather than pay this spell's mana cost. Inferno Trap deals 4 damage to target creature."
 *
 * Two different creatures hitting you (combat, or your own creatures' noncombat pings — the rulings
 * count both) spring the {R} cost; one creature, or a creature plus a noncreature spell, doesn't.
 */
class InfernoTrapScenarioTest : ScenarioTestBase() {

    private fun TestGame.castTrapForR(target: EntityId): ExecutionResult {
        val trap = state.getHand(player1Id).first { state.getEntity(it)?.get<CardComponent>()?.name == "Inferno Trap" }
        return execute(
            CastSpell(
                playerId = player1Id,
                cardId = trap,
                targets = listOf(ChosenTarget.Permanent(target)),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
            )
        )
    }

    private fun TestGame.ping(sorcerer: EntityId, target: ChosenTarget) {
        val result = execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = sorcerer,
                abilityId = cardRegistry.getCard("Prodigal Sorcerer")!!.activatedAbilities[0].id,
                targets = listOf(target),
            )
        )
        withClue("ping: ${result.error}") { result.error shouldBe null }
        resolveStack()
    }

    init {
        test("two attacking creatures connect, and the trap costs {R}") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
                .withCardInHand(1, "Inferno Trap")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(2)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Grizzly Bears" to 1, "Hill Giant" to 1)).error shouldBe null
            game.declareNoBlockers()
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            withClue("both creatures hit") { game.getLifeTotal(1) shouldBe 15 }
            game.passPriority()

            val giant = game.findPermanent("Hill Giant")!!
            game.castTrapForR(giant).error shouldBe null
            game.resolveStack()
            withClue("4 damage kills the Giant") { game.findPermanent("Hill Giant") shouldBe null }
        }

        test("your own creatures' noncombat damage counts too") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Prodigal Sorcerer", summoningSickness = false)
                .withCardOnBattlefield(1, "Prodigal Sorcerer", summoningSickness = false)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Inferno Trap")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val (first, second) = game.findPermanents("Prodigal Sorcerer")
            game.ping(first, ChosenTarget.Player(game.player1Id))
            withClue("one creature isn't enough") {
                game.castTrapForR(game.findPermanent("Hill Giant")!!).error shouldNotBe null
            }
            game.ping(second, ChosenTarget.Player(game.player1Id))
            game.castTrapForR(game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.findPermanent("Hill Giant") shouldBe null
        }

        test("one creature hitting twice plus a noncreature spell doesn't spring it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Prodigal Sorcerer", summoningSickness = false)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Inferno Trap")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.ping(game.findPermanent("Prodigal Sorcerer")!!, ChosenTarget.Player(game.player1Id))
            val shock = game.state.getHand(game.player1Id).first { game.state.getEntity(it)?.get<CardComponent>()?.name == "Shock" }
            game.execute(CastSpell(game.player1Id, shock, listOf(ChosenTarget.Player(game.player1Id)))).error shouldBe null
            game.resolveStack()
            withClue("Sorcerer and Shock both hit") { game.getLifeTotal(1) shouldBe 17 }

            game.castTrapForR(game.findPermanent("Hill Giant")!!).error shouldNotBe null
        }
    }
}
