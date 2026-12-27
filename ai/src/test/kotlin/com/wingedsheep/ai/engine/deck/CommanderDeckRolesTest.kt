package com.wingedsheep.ai.engine.deck

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * A search for a land is ramp however its filter says which land: "a land card with a basic land type"
 * (Sprouting Goblin) or a list of land types (Farseek). Only the first finds whichever color the deck lacks.
 */
class CommanderDeckRolesTest : ScenarioTestBase() {

    private val identity = setOf(Color.RED, Color.GREEN, Color.BLUE)

    init {
        test("a search for a land with a basic land type is ramp that fixes") {
            for (name in listOf("Sprouting Goblin", "Nervous Gardener", "Slimefoot's Survey", "Perilous Forays")) withClue(name) {
                val card = cardRegistry.getCard(name)!!
                CommanderDeckRoles.rolesOf(card) shouldContain DeckRole.RAMP
                CommanderDeckRoles.fixes(card, identity) shouldBe true
            }
        }

        test("a search for named land types is ramp that doesn't fix") {
            for (name in listOf("Farseek", "Nature's Lore")) withClue(name) {
                val card = cardRegistry.getCard(name)!!
                CommanderDeckRoles.rolesOf(card) shouldContain DeckRole.RAMP
                CommanderDeckRoles.fixes(card, identity) shouldBe false
            }
        }
    }
}
