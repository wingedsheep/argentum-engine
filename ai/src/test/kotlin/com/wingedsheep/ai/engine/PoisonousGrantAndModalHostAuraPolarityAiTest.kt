package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Two Future Sight Auras and the exile shuffle beside them:
 *
 * - Snake Cult Initiation grants its host poisonous 3 — "whenever this creature deals combat
 *   damage to a player, that player gets three poison counters". The player that combat damage
 *   reaches is one the host attacks, so the poison is a clock on an opponent: a gift to the host.
 *   The same reading lets Virulent Sliver's "all Slivers have poisonous 1" tag its intent.
 * - Quiet Disrepair's upkeep trigger lets its controller choose "destroy enchanted permanent" or
 *   "you gain 2 life": a mode that destroys the host is removal on a timer, so the Aura goes on an
 *   opponent's artifact or enchantment.
 * - Riftsweeper shuffles a face-up exiled card into its owner's library — taking a suspended or
 *   otherwise still-useful exiled card from its owner, aimed at an opponent's.
 *
 * Unread, each enchant slot was UNKNOWN and fell back to the removal ranking, which hangs the
 * poisonous grant on the opponent's creature.
 */
class PoisonousGrantAndModalHostAuraPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(id: String, position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = id, category = PuzzleCategory.LAST_CHANCE,
                expectation = "Enchant the side the Aura's abilities serve",
                aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    init {
        test("the poisonous grant, the destroy-the-host mode and the exile shuffle are read") {
            val initiation = cardRegistry.getCard("Snake Cult Initiation")!!
            TargetPolarityAnalyzer.forSpell(initiation) shouldBe listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(initiation).readFully shouldBe true

            val disrepair = cardRegistry.getCard("Quiet Disrepair")!!
            TargetPolarityAnalyzer.forSpell(disrepair) shouldBe listOf(TargetPolarity.HARMFUL)
            AiReadingAudit.read(disrepair).readFully shouldBe true

            AiReadingAudit.read(cardRegistry.getCard("Riftsweeper")!!).readFully shouldBe true
            AiReadingAudit.read(cardRegistry.getCard("Virulent Sliver")!!).readFully shouldBe true
        }

        test("Snake Cult Initiation goes on our creature, not on the opponent's") {
            decide("poisonous-grant-aura", { s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withCardInHand(1, "Snake Cult Initiation")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
            }) {
                shouldCast("Snake Cult Initiation")
                shouldTarget("Grizzly Bears")
            }
        }

        test("Quiet Disrepair goes on the opponent's artifact, not on ours") {
            decide("modal-destroy-host-aura", { s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardInHand(1, "Quiet Disrepair")
                    .withCardOnBattlefield(1, "Ornithopter")
                    .withCardOnBattlefield(2, "Millstone")
                    .build()
            }) {
                shouldCast("Quiet Disrepair")
                shouldTarget("Millstone")
            }
        }
    }
}
