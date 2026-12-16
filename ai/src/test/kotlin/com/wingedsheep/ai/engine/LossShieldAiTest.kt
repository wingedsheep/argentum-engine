package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "You can't lose the game this turn and your opponents can't win the game this turn. Until end of
 * turn, damage that would reduce your life total to less than 1 reduces it to 1 instead" (Angel's
 * Grace) — a turn-long shield its caster holds. Read like a prevention shield: no window of its own
 * to hold for, so the AI keeps it on an empty stack and raises it against the burn that would kill.
 */
class LossShieldAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    /** Bob's turn: Alice (the AI) at 3 life holds Angel's Grace and a Plains; Bob holds Lava Axe. */
    private fun theirTurn() = scenario()
        .withPlayers("Alice", "Bob")
        .withLifeTotal(1, 3)
        .withCardInHand(1, "Angel's Grace")
        .withLandsOnBattlefield(1, "Plains", 1)
        .withCardInHand(2, "Lava Axe")
        .withLandsOnBattlefield(2, "Mountain", 5)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.castsGrace(): Boolean {
        val action = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)
        return action is CastSpell &&
            state.getEntity(action.cardId)?.get<CardComponent>()?.name == "Angel's Grace"
    }

    init {
        test("Angel's Grace and Angel of Grace read fully, as protection") {
            for (card in listOf("Angel's Grace", "Angel of Grace")) {
                val reading = AiReadingAudit.read(cardRegistry.requireCard(card))
                withClue("$card: $reading") { reading.readFully shouldBe true }
            }
            intents.forName("Angel's Grace")!!.tags shouldContain IntentTag.PROTECTION
        }

        test("raised in response to a lethal Lava Axe") {
            val game = theirTurn()
            game.castSpellTargetingPlayer(2, "Lava Axe", 1).error shouldBe null
            game.passPriority().error shouldBe null
            game.state.priorityPlayerId shouldBe game.player1Id
            withClue("the AI should answer lethal burn with Angel's Grace") { game.castsGrace() shouldBe true }
        }

        test("kept in hand when nothing threatens the game") {
            val game = theirTurn()
            game.passPriority().error shouldBe null
            game.state.priorityPlayerId shouldBe game.player1Id
            game.castsGrace() shouldBe false
        }
    }
}
