package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.lea.cards.GrizzlyBears
import com.wingedsheep.mtg.sets.definitions.nph.cards.ReaperOfSheoldred
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Reaper of Sheoldred (NPH #72) — "Whenever a source deals damage to this creature, that source's
 * controller gets a poison counter."
 *
 * Player 1 always controls the Reaper; each test checks which player is poisoned, and how often.
 */
class ReaperOfSheoldredScenarioTest : ScenarioTestBase() {

    private fun burn(cardName: String, amount: Int) = card(cardName) {
        manaCost = "{0}"
        typeLine = "Instant"
        oracleText = "$cardName deals $amount damage to target creature."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.DealDamage(amount, t)
        }
    }

    private fun board(active: Int): ScenarioBuilder {
        val builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Reaper of Sheoldred", summoningSickness = false)
            .withActivePlayer(active)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(4) {
            builder.withCardInLibrary(1, "Swamp")
            builder.withCardInLibrary(2, "Swamp")
        }
        return builder
    }

    private fun TestGame.poison(player: EntityId): Int =
        state.getEntity(player)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    init {
        cardRegistry.register(ReaperOfSheoldred)
        cardRegistry.register(GrizzlyBears)
        cardRegistry.register(burn("Small Burn Test", 3))
        cardRegistry.register(burn("Big Burn Test", 6))

        context("Reaper of Sheoldred") {

            test("noncombat damage: the caster gets one poison counter, however much damage was dealt") {
                val game = board(active = 2).withCardInHand(2, "Small Burn Test").build()

                game.castSpell(2, "Small Burn Test", game.findPermanent("Reaper of Sheoldred")!!).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Reaper of Sheoldred") shouldBe true
                game.poison(game.player2Id) shouldBe 1
                game.poison(game.player1Id) shouldBe 0
            }

            test("its own controller's source poisons its own controller") {
                val game = board(active = 1).withCardInHand(1, "Small Burn Test").build()

                game.castSpell(1, "Small Burn Test", game.findPermanent("Reaper of Sheoldred")!!).error shouldBe null
                game.resolveStack()

                game.poison(game.player1Id) shouldBe 1
                game.poison(game.player2Id) shouldBe 0
            }

            test("damage that kills it still triggers") {
                val game = board(active = 2).withCardInHand(2, "Big Burn Test").build()

                game.castSpell(2, "Big Burn Test", game.findPermanent("Reaper of Sheoldred")!!).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(1, "Reaper of Sheoldred") shouldBe true
                game.poison(game.player2Id) shouldBe 1
                game.poison(game.player1Id) shouldBe 0
            }

            test("two blockers dealing combat damage at once are two sources, so two triggers") {
                val game = board(active = 1)
                    .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                    .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                    .build()
                val reaper = game.findPermanent("Reaper of Sheoldred")!!

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Reaper of Sheoldred" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.execute(
                    DeclareBlockers(
                        game.player2Id,
                        game.findPermanents("Grizzly Bears").associateWith { listOf(reaper) }
                    )
                ).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("a blocked infect creature poisons no one itself, so both counters are triggers") {
                    game.poison(game.player2Id) shouldBe 2
                }
                game.poison(game.player1Id) shouldBe 0
                game.isOnBattlefield("Reaper of Sheoldred") shouldBe true
            }
        }
    }
}
