package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.LymphSliver
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * "All Sliver creatures have absorb 1" (Lymph Sliver): the counted keyword `ABSORB_1` reads as a
 * combat upgrade, is worth something on the board, and takes its N off each hit in combat maths.
 */
class AbsorbReadingAiTest : FunSpec({

    test("Lymph Sliver reads fully, as a combat upgrade") {
        val reading = AiReadingAudit.read(LymphSliver)
        withClue("$reading") { reading.readFully shouldBe true }
        LymphSliver.script.staticAbilities.flatMap { CardIntentAnalyzer.staticTags(it) } shouldContain IntentTag.COMBAT_ENHANCEMENT
    }

    test("a 3/3 with absorb 1 beats a vanilla 3/3 and is valued above it") {
        val driver = GameTestDriver().apply {
            registerCards(TestCards.all + LymphSliver)
            initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val giant = driver.putCreatureOnBattlefield(driver.player1, "Hill Giant")
        val sliver = driver.putCreatureOnBattlefield(driver.player2, "Lymph Sliver")
        val state = driver.state
        val projected = state.projectedState

        CombatMath.wouldKillInCombat(state, projected, giant, sliver) shouldBe false
        CombatMath.wouldKillInCombat(state, projected, sliver, giant) shouldBe true
        CombatMath.duel(state, projected, giant, sliver) shouldBe (true to false)
        CombatMath.creatureValue(state, projected, sliver) shouldBeGreaterThan CombatMath.creatureValue(state, projected, giant)

        // A second Lymph Sliver is a second instance, so it adds to the first one's value.
        fun worth() = BoardPresence.permanentValue(
            driver.state, driver.state.projectedState, sliver, driver.state.getEntity(sliver)!!.get<CardComponent>()!!
        )
        val alone = worth()
        driver.putCreatureOnBattlefield(driver.player2, "Lymph Sliver")
        worth() shouldBe (alone + BoardPresence.ABSORB_POINT_VALUE plusOrMinus 1e-9)
    }
})
