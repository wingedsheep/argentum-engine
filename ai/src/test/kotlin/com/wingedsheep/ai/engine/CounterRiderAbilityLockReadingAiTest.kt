package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleResult
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToStackResponse
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Counter target activated or triggered ability. If a permanent's ability is countered this way,
 * activated abilities of that permanent can't be activated this turn" (Trickbind): the lock lands
 * on the countered ability's source ([com.wingedsheep.sdk.scripting.targets.EffectTarget.SourceOfAbility])
 * as the counter resolves, so its timing is the counter's — an ability on the stack — and the AI
 * spends it as the ability counter it is. Its target is an ability on the stack, which the AI
 * materializes as a `ChosenTarget.Spell` like any stack object (it used to build a `Permanent` and
 * drop the cast as illegal, so no "counter target ability" card was ever cast).
 */
class CounterRiderAbilityLockReadingAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit): PuzzleResult =
        runner.run(
            AiPuzzle(
                id = "counter-rider-ability-lock",
                category = PuzzleCategory.STACK_RESPONSE,
                expectation = "",
                aiSeat = 1,
                position = position,
                check = check,
            ),
            AiProfile.LIVE,
        )

    init {
        test("the activation lock on the countered ability's source is timed by the counter") {
            val reading = AiReadingAudit.read(cardRegistry.requireCard("Trickbind"))
            withClue("Trickbind: $reading") { reading.readFully shouldBe true }
        }

        test("Trickbind counters the Prodigal Sorcerer ping that would kill it") {
            val result = decide(
                position = { s ->
                    s.withPlayers()
                        .withActivePlayer(2)
                        .withCardOnBattlefield(2, "Prodigal Sorcerer")
                        .withLandsOnBattlefield(2, "Plains", 2)
                        .withLifeTotal(1, 1)
                        .withLandsOnBattlefield(1, "Island", 2)
                        .withCardInHand(1, "Trickbind")
                        .apply { repeat(4) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Plains") } }
                        .build()
                        .also { game ->
                            val sorcerer = game.findPermanent("Prodigal Sorcerer")!!
                            val ping = cardRegistry.requireCard("Prodigal Sorcerer").script.activatedAbilities.first()
                            game.execute(
                                ActivateAbility(
                                    game.player2Id, sorcerer, ping.id,
                                    targets = listOf(ChosenTarget.Player(game.player1Id)),
                                )
                            ).error shouldBe null
                        }
                        .advanceToStackResponse(1)
                },
                check = { shouldCast("Trickbind") },
            )
            withClue(result.toString()) { result.passed shouldBe true }
        }
    }
}
