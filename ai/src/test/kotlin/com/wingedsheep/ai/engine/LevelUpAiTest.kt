package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.CounterThresholds
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.EnumerationMode
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.roe.cards.StudentOfWarfare
import com.wingedsheep.mtg.sets.definitions.roe.cards.VeneratedTeacher
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * The AI reads Level up (CR 702.87) through [CounterThresholds]: a leveler's level counters are
 * read as its striation thresholds (CR 711.2 — a range's upper end is where the next one starts),
 * so it stops levelling past the last one; and level counters put on
 * your levelers (Venerated Teacher) read as a pump.
 */
class LevelUpAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun TestGame.levels(id: EntityId, n: Int) {
        state = state.updateEntity(id) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withCounters(CounterType.LEVEL, n))
        }
    }

    private fun board(level: Int): Pair<TestGame, EntityId> {
        val game = scenario().withPlayers()
            .withActivePlayer(1)
            .withCardOnBattlefield(1, "Student of Warfare")
            .withLandsOnBattlefield(1, "Plains", 1)
            .apply { repeat(6) { withCardInLibrary(1, "Plains"); withCardInLibrary(2, "Plains") } }
            .build()
        val student = game.findPermanent("Student of Warfare")!!
        game.levels(student, level)
        return game.advanceToPriority(1, Step.PRECOMBAT_MAIN) to student
    }

    private fun TestGame.levelUpOffer(student: EntityId) =
        services.legalActionEnumerator.enumerate(state, player1Id, EnumerationMode.ACTIONS_ONLY)
            .first { (it.action as? ActivateAbility)?.sourceId == student }

    init {
        cardRegistry.register(listOf(StudentOfWarfare, VeneratedTeacher))

        test("a leveler's level counters are read as its striation thresholds") {
            val student = cardRegistry.getCard("Student of Warfare")!!
            CounterThresholds.reading(student, student.script.activatedAbilities.single())!!.thresholds shouldContainExactly
                listOf(2, 7)
        }

        test("levelling past the last striation is idle; below it is not") {
            val (low, lowStudent) = board(level = 6)
            CounterThresholds.idle(low.state, low.levelUpOffer(lowStudent).action, intents) shouldBe false
            val (high, highStudent) = board(level = 7)
            CounterThresholds.idle(high.state, high.levelUpOffer(highStudent).action, intents) shouldBe true
        }

        test("at LEVEL 7+, the AI does not spend its mana levelling further") {
            val (game, student) = board(level = 7)
            val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
            withClue("chose $action") { (action as? ActivateAbility)?.sourceId shouldNotBe student }
        }

        test("level counters on your levelers read as a pump") {
            val teacher = cardRegistry.getCard("Venerated Teacher")!!
            CardIntentAnalyzer.analyze(teacher).tags shouldContain IntentTag.PUMP
        }
    }
}
