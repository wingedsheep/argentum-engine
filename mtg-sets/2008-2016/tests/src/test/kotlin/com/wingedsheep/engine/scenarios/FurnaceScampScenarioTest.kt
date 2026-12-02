package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.FurnaceScamp
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Furnace Scamp (NPH #84) — {R} Creature — Phyrexian Beast, 1/1.
 *
 *   Whenever this creature deals combat damage to a player, you may sacrifice it. If you do, this
 *   creature deals 3 damage to that player.
 */
class FurnaceScampScenarioTest : ScenarioTestBase() {

    /** The Scamp has connected for 1 and its trigger is on the stack. */
    private fun scampConnects(withCollar: Boolean = false): TestGame {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Furnace Scamp")
            .withCardInHand(1, "Lightning Bolt")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        if (withCollar) builder = builder.withCardAttachedTo(1, "Basilisk Collar", "Furnace Scamp")
        val game = builder.build()

        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Furnace Scamp" to 2)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareNoBlockers().error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        game.getLifeTotal(2) shouldBe 19
        return game
    }

    init {
        test("sacrificing it deals 3 damage to the damaged player") {
            val game = scampConnects()
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Furnace Scamp") shouldBe true
            game.getLifeTotal(2) shouldBe 16
            game.getLifeTotal(1) shouldBe 20
        }

        test("declining keeps the Scamp and deals no more damage") {
            val game = scampConnects()
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Furnace Scamp") shouldBe true
            game.getLifeTotal(2) shouldBe 19
        }

        test("if the Scamp leaves before the trigger resolves, no damage is dealt") {
            val game = scampConnects()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Furnace Scamp")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Furnace Scamp") shouldBe true

            if (game.hasPendingDecision()) {
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()
            }
            game.state.stack.isEmpty() shouldBe true
            game.getLifeTotal(2) shouldBe 19
        }

        test("the sacrificed Scamp is the source, using its last-known lifelink") {
            val game = scampConnects(withCollar = true)
            game.getLifeTotal(1) shouldBe 21
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 16
            game.getLifeTotal(1) shouldBe 24
        }

        test("in multiplayer only the damaged player is dealt 3 damage") {
            val d = GameTestDriver()
            d.registerCards(TestCards.all + FurnaceScamp)
            val (p1, p2, p3) = d.initMultiplayer(List(3) { Deck.of("Mountain" to 40) })
            d.passPriorityUntil(Step.PRECOMBAT_MAIN)
            val scamp = d.putCreatureOnBattlefield(p1, "Furnace Scamp").also { d.removeSummoningSickness(it) }
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(p1, listOf(scamp), p3).error shouldBe null

            var guard = 0
            while (guard++ < 30 && d.pendingDecision == null) d.bothPass()
            val decision = d.pendingDecision as YesNoDecision
            withClue("the Scamp's controller chooses") { decision.playerId shouldBe p1 }
            val startingLife = d.getLifeTotal(p2)
            d.getLifeTotal(p3) shouldBe startingLife - 1
            d.submitDecision(p1, YesNoResponse(decision.id, true)).error shouldBe null

            d.getLifeTotal(p3) shouldBe startingLife - 4
            d.getLifeTotal(p2) shouldBe startingLife
            d.getLifeTotal(p1) shouldBe startingLife
        }
    }
}
