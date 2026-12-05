package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Induce Despair (ROE #114) — {2}{B} instant. "As an additional cost to cast this spell, reveal a
 * creature card from your hand. Target creature gets -X/-X until end of turn, where X is the
 * revealed card's mana value."
 */
class InduceDespairScenarioTest : ScenarioTestBase() {
    init {
        fun board(revealable: List<String>) = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Induce Despair")
            .apply { revealable.forEach { withCardInHand(1, it) } }
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withLandsOnBattlefield(1, "Forest", 4)
            .withCardOnBattlefield(2, "Hill Giant")
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.handCard(name: String): EntityId =
            state.getHand(player1Id).first { state.getEntity(it)?.get<CardComponent>()?.name == name }

        fun TestGame.castRevealing(revealed: String, target: EntityId) = execute(
            CastSpell(
                playerId = player1Id,
                cardId = handCard("Induce Despair"),
                targets = listOf(ChosenTarget.Permanent(target)),
                additionalCostPayment = AdditionalCostPayment(revealedCards = listOf(handCard(revealed))),
            )
        )

        fun TestGame.pt(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }

        test("X is the revealed card's mana value; the revealed card stays in hand") {
            val game = board(listOf("Craw Wurm"))
            val giant = game.findPermanent("Hill Giant")!!

            game.castRevealing("Craw Wurm", giant).error shouldBe null
            game.resolveStack()

            withClue("Hill Giant 3/3 gets -6/-6 from a revealed Craw Wurm (mana value 6)") {
                game.findPermanent("Hill Giant") shouldBe null
            }
            game.state.getHand(game.player1Id) shouldContain game.handCard("Craw Wurm")
        }

        test("a smaller revealed card shrinks the target without killing it") {
            val game = board(listOf("Grizzly Bears"))
            val giant = game.findPermanent("Hill Giant")!!

            game.castRevealing("Grizzly Bears", giant).error shouldBe null
            game.resolveStack()

            withClue("Grizzly Bears has mana value 2: 3/3 becomes 1/1") { game.pt(giant) shouldBe (1 to 1) }
        }

        test("X is still the revealed card's mana value after it has left the hand") {
            val game = board(listOf("Ambush Viper"))
            val giant = game.findPermanent("Hill Giant")!!

            game.castRevealing("Ambush Viper", giant).error shouldBe null
            withClue("flash the revealed card in response, so it is gone from hand at resolution") {
                game.execute(CastSpell(game.player1Id, game.handCard("Ambush Viper"))).error shouldBe null
            }
            game.resolveStack()

            game.findPermanent("Ambush Viper") shouldNotBe null
            withClue("the captured mana value 2 still applies: 3/3 becomes 1/1") { game.pt(giant) shouldBe (1 to 1) }
        }

        test("only a creature card can be revealed") {
            val game = board(listOf("Giant Growth", "Grizzly Bears"))
            val giant = game.findPermanent("Hill Giant")!!

            withClue("a noncreature card can't pay the reveal") {
                (game.castRevealing("Giant Growth", giant).error != null) shouldBe true
            }
            val cast = game.getLegalActions(1)
                .first { (it.action as? CastSpell)?.cardId == game.handCard("Induce Despair") }
            cast.additionalCostInfo!!.validRevealTargets shouldBe listOf(game.handCard("Grizzly Bears"))
        }
    }
}
