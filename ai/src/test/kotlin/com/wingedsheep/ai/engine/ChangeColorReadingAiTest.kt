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
 * "Target artifact creature becomes blue until end of turn" (Grand Architect), "target spell or
 * permanent becomes red" (Chaoslace): a colour fights nothing of its own, so the slot is
 * [TargetPolarity.FLEXIBLE] — both sides open to the simulation — unless the source itself pays
 * off that colour on its controller's side. Grand Architect's "other blue creatures you control
 * get +1/+1" and blue-creature mana ability want our own artifact creature blue: a gift.
 *
 * Unread, the slot was UNKNOWN and the colour change had no intent reading.
 */
class ChangeColorReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a colour the source rewards is a gift; a bare colour change keeps both sides open") {
            val architect = card("Grand Architect")
            TargetPolarityAnalyzer.forAbility(architect, architect.script.activatedAbilities.first()) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
            TargetPolarityAnalyzer.forSpell(card("Chaoslace")) shouldBe listOf(TargetPolarity.FLEXIBLE)
        }

        test("Grand Architect reads fully") {
            val reading = AiReadingAudit.read(card("Grand Architect"))
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }

        test("Grand Architect turns our artifact creature blue, not theirs") {
            val result = runner.run(
                AiPuzzle(
                    id = "grand-architect-colour", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "Make our own artifact creature blue for the lord bonus", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Island", 1)
                            .withCardOnBattlefield(1, "Grand Architect")
                            .withCardOnBattlefield(1, "Ornithopter")
                            .withCardOnBattlefield(2, "Memnite")
                            .build()
                    },
                    check = {
                        shouldActivate("Grand Architect")
                        shouldTarget("Ornithopter")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
