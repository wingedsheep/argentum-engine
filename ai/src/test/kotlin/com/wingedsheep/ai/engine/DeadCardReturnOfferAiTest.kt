package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.GraveyardSynergy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.LimDulTheNecromancer
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Whenever a creature an opponent controls dies, you may pay {1}{B}. If you do, return that card to
 * the battlefield under your control" (Lim-Dûl the Necromancer): the AI takes the body for the mana,
 * and doesn't fill its own graveyard for a card that never looks at it.
 */
class DeadCardReturnOfferAiTest : ScenarioTestBase() {

    init {
        test("the AI pays {1}{B} to take the opponent's dead creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lim-Dûl the Necromancer")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withActivePlayer(1)
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            var guard = 0
            while (game.state.pendingDecision == null && guard++ < 10) {
                game.execute(PassPriority(game.state.priorityPlayerId!!))
            }
            val decision = game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()

            val simulator = GameSimulator(cardRegistry)
            val responder = DecisionResponder(
                simulator, AIPlayer.defaultEvaluator(), intents = IntentCatalog.of(cardRegistry)
            )
            simulator.decisionResolver = { s, d -> responder.respond(s, d, d.playerId) }
            (responder.respond(game.state, decision, game.player1Id) as YesNoResponse).choice shouldBe true
        }

        test("returning the card that just died is no reason to stock our own graveyard") {
            GraveyardSynergy.isPayoff(LimDulTheNecromancer) shouldBe false
            SynergyAxes.of(LimDulTheNecromancer).rewards shouldNotContain SynergyAxis.GRAVEYARD
        }
    }
}
