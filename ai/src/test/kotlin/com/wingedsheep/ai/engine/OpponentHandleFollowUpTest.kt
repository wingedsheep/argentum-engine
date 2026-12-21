package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The Strategist's handle follow-ups (`handleFollowUps`): Knight of the Holy Nimbus regenerates
 * whenever it would be destroyed, and its "{2}: This creature can't be regenerated this turn. Only
 * your opponents may activate this ability" is the handle it leaves its opponents. With Murder and
 * the mana for both, the AI pulls the handle first and then kills the Knight; with a play the
 * handle changes nothing for, or without the mana for both, it never spends the {2}.
 */
class OpponentHandleFollowUpTest : ScenarioTestBase() {

    private fun TestGame.choice() = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)

    private fun TestGame.letAiPlayOutMain(limit: Int = 20) {
        val ai = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE)
        repeat(limit) {
            if (state.step != Step.PRECOMBAT_MAIN) return
            val decision = state.pendingDecision
            if (decision != null) {
                execute(SubmitDecision(decision.playerId, ai.respondToDecision(state, decision))).error shouldBe null
                return@repeat
            }
            val priority = state.priorityPlayerId ?: return
            execute(if (priority == player1Id) ai.chooseAction(state) else PassPriority(priority)).error shouldBe null
        }
    }

    private fun position(spell: String, swamps: Int = 5) = scenario().withPlayers()
        .withTurnNumber(6)
        .withLandsOnBattlefield(1, "Swamp", swamps)
        .withCardInHand(1, spell)
        .apply { repeat(10) { withCardInLibrary(1, "Swamp") } }
        .withCardOnBattlefield(2, "Knight of the Holy Nimbus")
        .withLandsOnBattlefield(2, "Plains", 3)
        .apply { repeat(10) { withCardInLibrary(2, "Plains") } }
        .build()
        .advanceToPriority(1, Step.PRECOMBAT_MAIN)

    init {
        test("with Murder and five lands, the AI switches the Knight's regeneration off first") {
            val game = position("Murder")
            val activation = game.choice().shouldBeInstanceOf<ActivateAbility>()
            activation.sourceId shouldBe game.findPermanent("Knight of the Holy Nimbus")
        }

        test("the {2} and Murder then put the Knight in the graveyard") {
            val game = position("Murder")
            game.letAiPlayOutMain()
            game.isOnBattlefield("Knight of the Holy Nimbus") shouldBe false
        }

        test("a play the handle changes nothing for is made without pulling it") {
            val game = position("Hypnotic Specter")
            val cast = game.choice().shouldBeInstanceOf<CastSpell>()
            game.state.getEntity(cast.cardId)?.get<CardComponent>()?.name shouldBe "Hypnotic Specter"
        }

        test("with the Knight blocking its Hill Giant, the AI switches the regeneration off before damage") {
            val game = scenario().withPlayers()
                .withTurnNumber(6)
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(1, "Hill Giant")
                .apply { repeat(10) { withCardInLibrary(1, "Swamp") } }
                .withCardOnBattlefield(2, "Knight of the Holy Nimbus")
                .withLandsOnBattlefield(2, "Plains", 3)
                .apply { repeat(10) { withCardInLibrary(2, "Plains") } }
                .build()
                .advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.advanceToDeclaration(2, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Knight of the Holy Nimbus" to listOf("Hill Giant"))).error shouldBe null
            game.advanceToPriority(1, Step.DECLARE_BLOCKERS)
            val activation = game.choice().shouldBeInstanceOf<ActivateAbility>()
            activation.sourceId shouldBe game.findPermanent("Knight of the Holy Nimbus")
            game.execute(activation).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.isOnBattlefield("Knight of the Holy Nimbus") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("Clergy of the Holy Nimbus: its {1} is paid only with the Doom Blade that then kills it") {
            // Off this test's first draft: the AI paid the Clergy's {1} on a playout's promise, then
            // held Doom Blade as too good for a 1/1. The switch is now priced as the pair, judged
            // as the Doom Blade's own decision judges it, so the next decision makes the second half.
            val game = scenario().withPlayers()
                .withTurnNumber(6)
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInHand(1, "Doom Blade")
                .apply { repeat(10) { withCardInLibrary(1, "Swamp") } }
                .withCardOnBattlefield(2, "Clergy of the Holy Nimbus")
                .withLandsOnBattlefield(2, "Plains", 3)
                .apply { repeat(10) { withCardInLibrary(2, "Plains") } }
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.choice().shouldBeInstanceOf<ActivateAbility>().sourceId shouldBe game.findPermanent("Clergy of the Holy Nimbus")
            game.letAiPlayOutMain()
            game.isOnBattlefield("Clergy of the Holy Nimbus") shouldBe false
            game.isInHand(1, "Doom Blade") shouldBe false
        }

        test("without the mana for both, the {2} is never spent") {
            val game = position("Murder", swamps = 3)
            (game.choice() as? ActivateAbility)?.sourceId shouldNotBe game.findPermanent("Knight of the Holy Nimbus")
        }
    }
}
