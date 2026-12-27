package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleResult
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "This land becomes a 1/1 black Skeleton creature with '{B}: Regenerate this creature' until end
 * of turn" (Spawning Pool): the activated ability granted alongside a manland's own animation
 * lives on that body and leaves with it at cleanup, so it rides on the animation and is timed as
 * the animation is. Unread, the grant left the whole activation with no end-of-turn window.
 */
class AnimationGrantedAbilityTimingAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit): PuzzleResult =
        runner.run(
            AiPuzzle(
                id = "animation-granted-ability", category = PuzzleCategory.PRIORITY_TIMING,
                expectation = "", aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )

    private fun poolBoard(s: ScenarioBuilder): TestGame =
        s.withPlayers()
            .withActivePlayer(1)
            .withLandsOnBattlefield(1, "Swamp", 2)
            .withCardOnBattlefield(1, "Spawning Pool")
            .withCardOnBattlefield(2, "Hill Giant")
            .build()

    init {
        test("a triggered or static ability granted to an animated land shares its timing") {
            for (name in listOf("Genju of the Fields", "Genju of the Realm")) {
                val card = cardRegistry.requireCard(name)
                val animation = card.script.activatedAbilities.single().effect
                ExpiringGrantWindow.hasExpiringReading(animation, creatureGrants = true, source = card) shouldBe true
            }
        }

        test("hold group prevention after combat when no damage is pending") {
            val name = "Kitsune Palliator"
            val card = cardRegistry.requireCard(name)
            AiReadingAudit.read(card).readFully shouldBe true
            val result = decide({ s ->
                s.withPlayers().withCardOnBattlefield(1, name).withCardOnBattlefield(2, "Hill Giant")
                    .build().advanceToPriority(1, Step.POSTCOMBAT_MAIN)
            }) { shouldNotActivate(name) }
            withClue(result.failure ?: result.move) { result.passed shouldBe true }
        }

        test("the added creature types last only as long as the animation, so hold it after combat") {
            val name = "Nantuko Monastery"
            val card = cardRegistry.requireCard(name)
            AiReadingAudit.read(card).readFully shouldBe true
            SynergyAxes.of(card).tribes shouldBe setOf(Subtype("Insect"), Subtype("Monk"))
            val result = decide({ s ->
                s.withPlayers()
                    .withCardOnBattlefield(1, name)
                    .withCardOnBattlefield(1, "Plains")
                    .withCardOnBattlefield(1, "Forest")
                    .apply { repeat(7) { withCardInGraveyard(1, "Forest") } }
                    .build().advanceToPriority(1, Step.POSTCOMBAT_MAIN)
            }) { shouldNotActivate(name) }
            withClue(result.failure ?: result.move) { result.passed shouldBe true }
        }

        test("Spawning Pool's animation, regeneration grant and all, has an end-of-turn reading") {
            val pool = cardRegistry.getCard("Spawning Pool")!!
            val animation = pool.script.activatedAbilities.last().effect
            ExpiringGrantWindow.hasExpiringReading(animation, creatureGrants = true, source = pool) shouldBe true
            AiReadingAudit.read(pool).readFully shouldBe true
        }

        test("Spawning Pool is not animated in our postcombat main, with no fight left this turn") {
            val result = decide({ poolBoard(it).advanceToPriority(1, Step.POSTCOMBAT_MAIN) }) {
                shouldNotActivate("Spawning Pool")
            }
            withClue("the animation and the ability riding on it buy a body cleanup erases: chose ${result.move} — ${result.failure}") {
                result.passed shouldBe true
            }
        }
    }
}
