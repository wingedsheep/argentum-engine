package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Exile X target cards from target player's graveyard. For each card exiled this way, that player
 * loses 1 life and you gain 1 life" (Suffer the Past): an exactly-X card slot that reads the
 * player slot before it. The AI reads the exiled graveyard cards as graveyard hate aimed at the
 * opponent, and narrows each X it considers to the players whose graveyard holds X cards — so it
 * never announces an X its chosen player's graveyard can't fill.
 */
class DependentXTargetCountAiTest : ScenarioTestBase() {

    private fun aiFor(playerId: EntityId) = AIPlayer.create(cardRegistry, playerId)
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("the exiled graveyard cards read as harmful, like the drained player") {
            val spell = cardRegistry.getCard("Suffer the Past")!!.script
            intents.effectTargetPolarities(spell.spellEffect!!, spell.targetRequirements) shouldBe
                listOf(TargetPolarity.HARMFUL, TargetPolarity.HARMFUL)
        }

        test("the AI drains the opponent for exactly the cards their graveyard holds, for the win") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Suffer the Past")
                .withLandsOnBattlefield(1, "Swamp", 5)
                // Our own graveyard is fuller: an X of 3 or 4 could only target us.
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Ornithopter")
                .withCardInGraveyard(1, "Millstone")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Hill Giant")
                // Two life: X = 2 at the opponent is lethal; X = 4 at our own graveyard drains us.
                .withLifeTotal(2, 2)
                // The opponent's end step: the last window to use an instant before our turn.
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .inPhase(Phase.ENDING, Step.END)
                .build()

            val offer = com.wingedsheep.engine.legalactions.LegalActionEnumerator.create(cardRegistry)
                .enumerate(game.state, game.player1Id).single { it.action is CastSpell }
            withClue("an X of 3 only our own four-card graveyard can fill") {
                XCostSelection.narrowToX(game.state, offer, 3)!!.targetRequirements!!.first().validTargets shouldBe
                    listOf(game.player1Id)
            }

            val cast = aiFor(game.player1Id).chooseAction(game.state).shouldBeInstanceOf<CastSpell>()
            game.state.getEntity(cast.cardId)?.get<CardComponent>()?.name shouldBe "Suffer the Past"
            withClue("the opponent is the drained player") {
                cast.targets.first() shouldBe ChosenTarget.Player(game.player2Id)
            }
            withClue("X matches the opponent's two graveyard cards, both targeted") {
                cast.xValue shouldBe 2
                cast.targets.drop(1).map { (it as ChosenTarget.Card).cardId } shouldContainExactlyInAnyOrder
                    game.state.getGraveyard(game.player2Id)
            }
            withClue("the cast it chose is legal") { game.execute(cast).error shouldBe null }
        }
    }
}
