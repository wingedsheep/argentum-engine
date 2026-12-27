package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.ai.puzzles.advanceToStackResponse
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseReplacementDecision
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.ReplacementChosenResponse
import com.wingedsheep.engine.state.components.identity.TextReplacement
import com.wingedsheep.engine.state.components.identity.TextReplacementCategory
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * When the AI changes a word, on what, and into what ([com.wingedsheep.sdk.scripting.effects.ChangeWordInTextEffect]:
 * Alter Reality, Glamerdye, Sleight of Mind). It used to take the first replacement offered whatever
 * the board, and never tried a spell as the target.
 */
class AlterRealityAiTest : ScenarioTestBase() {

    private fun board(activeSeat: Int, mine: String, theirs: String, instant: String? = null) = scenario()
        .withPlayers()
        .withTurnNumber(8)
        .withActivePlayer(activeSeat)
        .withLandsOnBattlefield(1, "Island", 3)
        .withLandsOnBattlefield(2, "Swamp", 4)
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withCardInHand(1, "Alter Reality")
        .withCardOnBattlefield(1, mine)
        .withCardOnBattlefield(2, theirs)
        .apply {
            instant?.let { withCardInHand(2, it) }
            repeat(5) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Swamp") }
        }
        .build()

    private fun TestGame.ai() = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE)
    private fun TestGame.choice(): GameAction = ai().chooseAction(state)

    /** The AI answers [instant] aimed at its [creature] with Alter Reality; returns that game, all resolved. */
    private fun answered(instant: String, creature: String, words: Pair<String, String>, target: TestGame.() -> ChosenTarget) {
        val game = board(2, creature, "Grizzly Bears", instant).advanceToPriority(2, Step.PRECOMBAT_MAIN)
        game.castSpell(2, instant, game.findPermanent(creature)!!).error shouldBe null
        game.advanceToStackResponse(1)
        val cast = game.choice().shouldBeInstanceOf<CastSpell>()
        cast.targets shouldBe listOf(game.target())
        game.execute(cast).error shouldBe null
        var passes = 0
        while (game.state.pendingDecision == null && passes++ < 6) game.execute(PassPriority(game.state.priorityPlayerId!!))
        val decision = game.state.pendingDecision.shouldBeInstanceOf<ChooseReplacementDecision>()
        val answer = game.ai().respondToDecision(game.state, decision).shouldBeInstanceOf<ReplacementChosenResponse>()
        (decision.fromOptions[answer.fromIndex] to decision.toOptions[answer.toIndex]) shouldBe words
        game.submitDecision(answer).error shouldBe null
        game.resolveStack()
        withClue("$creature survives $instant") { game.isOnBattlefield(creature) shouldBe true }
    }

    init {
        test("a removal spell is made unable to hit the creature it targets") {
            answered("Terror", "Hill Giant", "Black" to "Red") { ChosenTarget.Spell(state.stack.last()) }
        }

        test("a creature's protection is turned toward the burn aimed at it") {
            answered("Lightning Bolt", "White Knight", "Black" to "Red") {
                ChosenTarget.Permanent(findPermanent("White Knight")!!)
            }
        }

        test("it is held while changing a word would do nothing") {
            for ((mine, theirs) in listOf("Hill Giant" to "Grizzly Bears", "White Knight" to "Black Knight")) {
                withClue("$mine against $theirs") {
                    board(1, mine, theirs).advanceToPriority(1, Step.PRECOMBAT_MAIN).choice()
                        .shouldBeInstanceOf<PassPriority>()
                    board(2, mine, theirs).advanceToPriority(1, Step.END).choice().shouldBeInstanceOf<PassPriority>()
                }
            }
        }

        test("blocks are planned by an attacker's changed words, as the engine judges them") {
            // Sacred Knight can't be blocked by black and/or red creatures; black now reads green.
            val game = board(1, "Sacred Knight", "Grizzly Bears")
            val knight = game.findPermanent("Sacred Knight")!!
            fun bearsCanBlock() = CombatMath.canBeBlockedBy(
                game.state, game.state.projectedState, knight, game.findPermanent("Grizzly Bears")!!, cardRegistry,
            )
            bearsCanBlock() shouldBe true
            game.state = game.state.updateEntity(knight) {
                it.with(TextReplacementComponent(listOf(TextReplacement("Black", "Green", TextReplacementCategory.COLOR_WORD))))
            }
            bearsCanBlock() shouldBe false
        }
    }
}
