package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.SelfAnimation
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe

/**
 * Rusted Relic ("this artifact is a 5/5 Golem artifact creature as long as you control three or
 * more artifacts") was an unreadable permanent to the AI: 0.5 on the board while it sat inert,
 * its statics "not recognised". [SelfAnimation] reads the creature it makes itself.
 */
class SelfAnimationReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        val intents = IntentCatalog.of(cardRegistry)

        fun relicValue(vararg others: String): Double {
            var builder = scenario().withPlayers().withCardOnBattlefield(1, "Rusted Relic")
            others.forEach { builder = builder.withCardOnBattlefield(1, it) }
            val game = builder.build()
            val id = game.findPermanent("Rusted Relic")!!
            val component = game.state.getEntity(id)!!.get<CardComponent>()!!
            return BoardPresence.permanentValue(
                game.state, game.state.projectedState, id, component, intents, AiProfile.LIVE.creatureValuation,
            )
        }

        test("the self-animation is read as a conditional 5/5 body, and its statics as read") {
            SelfAnimation.body(card("Rusted Relic")) shouldBe SelfAnimation.Body(5, 5, conditional = true)
            SelfAnimation.body(card("Warden of the Wall")) shouldBe SelfAnimation.Body(2, 3, conditional = true)
            SelfAnimation.body(card("Ornithopter")) shouldBe null
            // A planeswalker that becomes a creature stays priced as a planeswalker.
            SelfAnimation.body(card("Gideon Blackblade")) shouldBe null
            AiReadingAudit.read(card("Rusted Relic")).abilities.all { it.body }.shouldBeTrue()
        }

        test("an inert Relic is worth a share of the 5/5, and the animated Relic the whole creature") {
            val body = BoardPresence.creatureBodyValue(5, 5, emptySet(), diminishingReturns = true)
            val inert = relicValue()
            inert shouldBe (SelfAnimation.CONDITIONAL_SHARE * body plusOrMinus 1e-9)
            inert shouldBeGreaterThan 0.5
            inert shouldBeLessThan relicValue("Ornithopter", "Memnite")
        }
    }
}
