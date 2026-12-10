package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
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
 * "{R/G}: Target spell can't be countered." (Vexing Shusher): a counter shield over one spell on the
 * stack, read as protection and spent only when a counterspell is aimed at that spell — on a spell
 * nobody is countering, the mana buys nothing.
 */
class SpellUncounterableActivationAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }
    private val policy by lazy { HoldPolicy(intents, refuseUnspendableGrants = true) }

    init {
        val shusher = cardRegistry.getCard("Vexing Shusher")!!
        val shushId = shusher.script.activatedAbilities.single().id

        test("Vexing Shusher's ability reads as protection") {
            CardIntentAnalyzer.analyze(shusher).tags shouldContain IntentTag.PROTECTION
        }

        test("held over our own uncontested spell, released into a counterspell aimed at it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Vexing Shusher")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(2, "Cancel")
                .withLandsOnBattlefield(2, "Island", 3)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Island")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            val bears = game.state.stack.single { game.state.getEntity(it)?.get<CardComponent>()?.name == "Grizzly Bears" }
            val shush = ActivateAbility(game.player1Id, game.findPermanent("Vexing Shusher")!!, shushId, listOf(ChosenTarget.Spell(bears)))

            withClue("nothing counters the Bears, so the shield would be thrown away") {
                policy.verdictFor(game.state, game.player1Id, "Vexing Shusher", activation = shush) shouldBe TimingVerdict.NoWindow
            }

            game.execute(PassPriority(game.player1Id))
            game.execute(
                CastSpell(game.player2Id, game.findCardsInHand(2, "Cancel").first(), listOf(ChosenTarget.Spell(bears)))
            ).error shouldBe null
            game.execute(PassPriority(game.player2Id))
            withClue("Cancel aimed at the Bears is the window the shield answers") {
                policy.verdictFor(game.state, game.player1Id, "Vexing Shusher", activation = shush) shouldNotBe TimingVerdict.NoWindow
            }
        }
    }
}
