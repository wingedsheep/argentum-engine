package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "Spells you control can't be countered by blue or black spells this turn, and creatures you
 * control can't be the targets of blue or black spells this turn." (Autumn's Veil): a shield over
 * our side that is spent only on a spell cast at us before cleanup.
 *
 * Unread, it had no intent and no timing, so the AI could fire it on an empty stack and throw it
 * away. Read as protection, it is held for the removal aimed at our creature or the counterspell
 * aimed at our spell.
 */
class SpellShieldReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }
    private val policy by lazy { HoldPolicy(intents, refuseUnspendableGrants = true) }

    init {
        test("Autumn's Veil reads as protection") {
            val veil = cardRegistry.getCard("Autumn's Veil")!!
            CardIntentAnalyzer.analyze(veil).tags shouldContain IntentTag.PROTECTION
        }

        test("held on an empty stack, released into Doom Blade on our creature") {
            val idle = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Autumn's Veil")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Swamp")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val idleCast = CastSpell(idle.player1Id, idle.findCardsInHand(1, "Autumn's Veil").first())
            withClue("nothing is cast at us, so the shield would be thrown away") {
                policy.verdictFor(idle.state, idle.player1Id, "Autumn's Veil", cast = idleCast) shouldBe TimingVerdict.NoWindow
            }

            val threatened = scenario().withPlayers()
                .withActivePlayer(2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Autumn's Veil")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInHand(2, "Doom Blade")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Swamp")
                .build().advanceToPriority(2, Step.PRECOMBAT_MAIN)
            threatened.castSpell(2, "Doom Blade", threatened.findPermanent("Grizzly Bears")!!).error shouldBe null
            val cast = CastSpell(threatened.player1Id, threatened.findCardsInHand(1, "Autumn's Veil").first())
            withClue("Doom Blade on the stack is the window the targeting shield answers") {
                policy.verdictFor(threatened.state, threatened.player1Id, "Autumn's Veil", cast = cast) shouldNotBe
                    TimingVerdict.NoWindow
            }
        }

        test("released into a counterspell aimed at our spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Autumn's Veil")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(2, "Counterspell")
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Island")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.castSpell(1, "Giant Growth", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.execute(PassPriority(game.player1Id))
            val growth = game.state.stack.first { game.state.getEntity(it)?.get<CardComponent>()?.name == "Giant Growth" }
            game.execute(
                CastSpell(game.player2Id, game.findCardsInHand(2, "Counterspell").first(), listOf(ChosenTarget.Spell(growth)))
            ).error shouldBe null
            val cast = CastSpell(game.player1Id, game.findCardsInHand(1, "Autumn's Veil").first())
            withClue("a counterspell aimed at our Giant Growth is the window the counter shield answers") {
                policy.verdictFor(game.state, game.player1Id, "Autumn's Veil", cast = cast) shouldNotBe TimingVerdict.NoWindow
            }
        }
    }
}
