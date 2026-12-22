package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.chk.cards.KumanoMasterYamabushi
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Weathered Bodyguards — while untapped, takes the combat damage unblocked creatures would deal
 * to its controller. Morph {3}{W}.
 */
class WeatheredBodyguardsScenarioTest : ScenarioTestBase() {

    private fun TestGame.damageOnBodyguards(): Int =
        state.getEntity(findPermanent("Weathered Bodyguards")!!)?.get<DamageComponent>()?.amount ?: 0

    private fun TestGame.attack(vararg attackers: String, defender: Int = 2) {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(attackers.associateWith { defender }).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
    }

    /** Player 1 has cast the Bodyguards face down; player 2's Hill Giant now attacks unblocked. */
    private fun faceDownThenAttacked(): TestGame {
        val game = scenario().withPlayers()
            .withCardInHand(1, "Weathered Bodyguards")
            .withLandsOnBattlefield(1, "Plains", 7)
            .withCardOnBattlefield(2, "Hill Giant")
            .withCardInLibrary(1, "Plains")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val bodyguards = game.findCardsInHand(1, "Weathered Bodyguards").single()
        game.execute(CastSpell(game.player1Id, bodyguards, castFaceDown = true)).error shouldBe null
        game.resolveStack()
        game.passUntilPhase(Phase.ENDING, Step.END)
        game.attack("Hill Giant", defender = 1)
        game.declareNoBlockers().error shouldBe null
        return game
    }

    init {
        test("one Bodyguards takes the combat damage of every unblocked attacker, with no spillover") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Weathered Bodyguards")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.attack("Grizzly Bears", "Craw Wurm")
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(2) shouldBe 20
            game.isInGraveyard(2, "Weathered Bodyguards") shouldBe true
        }

        test("a tapped Bodyguards redirects nothing") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Weathered Bodyguards", tapped = true)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.attack("Hill Giant")
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(2) shouldBe 17
            game.damageOnBodyguards() shouldBe 0
        }

        test("a blocked creature's trample damage still hits the player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Colossal Dreadmaw")
                .withCardOnBattlefield(2, "Weathered Bodyguards")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.attack("Colossal Dreadmaw")
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Colossal Dreadmaw"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(2) shouldBe 16
            game.damageOnBodyguards() shouldBe 0
        }

        test("an unblocked creature's noncombat damage hits the player, its combat damage doesn't") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kumano, Master Yamabushi")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardOnBattlefield(2, "Weathered Bodyguards")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.attack("Kumano, Master Yamabushi")
            game.declareNoBlockers().error shouldBe null

            if (game.state.priorityPlayerId != game.player1Id) game.passPriority().error shouldBe null
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Kumano, Master Yamabushi")!!,
                    abilityId = KumanoMasterYamabushi.activatedAbilities.first().id,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                )
            ).error shouldBe null
            game.resolveStack()
            withClue("the ability's 1 damage isn't combat damage") {
                game.getLifeTotal(2) shouldBe 19
                game.damageOnBodyguards() shouldBe 0
            }

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 19
            game.damageOnBodyguards() shouldBe 4
        }

        test("face down it redirects nothing") {
            val game = faceDownThenAttacked()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(1) shouldBe 17
            game.damageOnBodyguards() shouldBe 0
        }

        test("turned face up after blocks, it takes that combat's damage") {
            val game = faceDownThenAttacked()
            if (game.state.priorityPlayerId != game.player1Id) game.passPriority().error shouldBe null
            val bodyguards = game.findPermanent("Weathered Bodyguards")!!
            game.execute(TurnFaceUp(game.player1Id, bodyguards)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(1) shouldBe 20
            game.damageOnBodyguards() shouldBe 3
        }
    }
}
