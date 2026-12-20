package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Opaline Sliver (TSP #244).
 *
 * "All Slivers have "Whenever this permanent becomes the target of a spell an opponent controls, you
 * may draw a card.""
 *
 * Under test: the targeted Sliver's controller draws (even when that isn't Opaline Sliver's
 * controller), the draw is optional, their own spells and opponents' abilities don't trigger it, a
 * non-Sliver has no trigger, and two Opaline Slivers are cumulative.
 */
class OpalineSliverScenarioTest : ScenarioTestBase() {

    private fun board(active: Int) = scenario()
        .withPlayers("Player1", "Player2")
        .withLandsOnBattlefield(active, "Forest", 2)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Plains")
        .withCardInLibrary(2, "Plains")
        .withActivePlayer(active)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("an opponent's spell lets the targeted Sliver's controller draw") {
            val game = board(active = 2)
                .withCardOnBattlefield(1, "Opaline Sliver")
                .withCardInHand(2, "Giant Growth")
                .build()
            game.castSpell(2, "Giant Growth", game.findPermanent("Opaline Sliver")!!).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>().playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null
            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 0
        }

        test("the draw can be declined") {
            val game = board(active = 2)
                .withCardOnBattlefield(1, "Opaline Sliver")
                .withCardInHand(2, "Giant Growth")
                .build()
            game.castSpell(2, "Giant Growth", game.findPermanent("Opaline Sliver")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 0
        }

        test("an opponent's Sliver draws for that opponent when you target it") {
            val game = board(active = 1)
                .withCardOnBattlefield(1, "Opaline Sliver")
                .withCardOnBattlefield(2, "Sinew Sliver")
                .withCardInHand(1, "Giant Growth")
                .build()
            game.castSpell(1, "Giant Growth", game.findPermanent("Sinew Sliver")!!).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>().playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.handSize(2) shouldBe 1
        }

        test("your own spell, an opponent's ability, and a non-Sliver target don't trigger it") {
            val own = board(active = 1)
                .withCardOnBattlefield(1, "Opaline Sliver")
                .withCardInHand(1, "Giant Growth")
                .build()
            own.castSpell(1, "Giant Growth", own.findPermanent("Opaline Sliver")!!).error shouldBe null
            withClue("own spell") { own.state.stack.size shouldBe 1 }

            val bears = board(active = 2)
                .withCardOnBattlefield(1, "Opaline Sliver")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(2, "Giant Growth")
                .build()
            bears.castSpell(2, "Giant Growth", bears.findPermanent("Grizzly Bears")!!).error shouldBe null
            withClue("non-Sliver") { bears.state.stack.size shouldBe 1 }

            val ability = board(active = 2)
                .withCardOnBattlefield(1, "Opaline Sliver")
                .withCardOnBattlefield(2, "Prodigal Sorcerer")
                .build()
            val pinger = ability.findPermanent("Prodigal Sorcerer")!!
            val tap = cardRegistry.getCard("Prodigal Sorcerer")!!.script.activatedAbilities.single().id
            ability.execute(
                com.wingedsheep.engine.core.ActivateAbility(
                    playerId = ability.player2Id,
                    sourceId = pinger,
                    abilityId = tap,
                    targets = listOf(
                        com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent(
                            ability.findPermanent("Opaline Sliver")!!
                        )
                    )
                )
            ).error shouldBe null
            withClue("ability, not a spell") { ability.state.stack.size shouldBe 1 }
        }

        test("two Opaline Slivers are cumulative") {
            val game = board(active = 2)
                .withCardOnBattlefield(1, "Opaline Sliver")
                .withCardOnBattlefield(1, "Opaline Sliver")
                .withCardOnBattlefield(1, "Sinew Sliver")
                .withCardInHand(2, "Giant Growth")
                .build()
            game.castSpell(2, "Giant Growth", game.findPermanent("Sinew Sliver")!!).error shouldBe null
            withClue("the spell and two triggers") { game.state.stack.size shouldBe 3 }
        }
    }
}
