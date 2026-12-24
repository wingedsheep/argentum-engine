package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class CollectionPipelineReadingAiTest : ScenarioTestBase() {
    private fun tags(name: String) = CardIntentAnalyzer.analyze(cardRegistry.requireCard(name)).tags

    init {
        test("a player choosing from the caster's revealed cards preserves their library origin") {
            tags("Manifold Insights") shouldContain IntentTag.DRAW
        }

        test("a card can be brought back from another player's graveyard or a shared selection") {
            tags("Dredge the Mire") shouldContain IntentTag.RECURSION
            tags("Tariel, Reckoner of Souls") shouldContain IntentTag.RECURSION
            tags("Grave Sifter") shouldContain IntentTag.RECURSION
            tags("Nahiri, the Lithomancer") shouldContain IntentTag.RECURSION
            tags("Sproutback Trudge") shouldContain IntentTag.RECURSION
        }

        test("a manifested creature depends on who gets it, and a face-down land is no creature") {
            tags("Scroll of Fate") shouldContain IntentTag.TOKEN_MAKER
            tags("Thieving Amalgam") shouldContain IntentTag.TOKEN_MAKER
            tags("Reality Shift") shouldNotContain IntentTag.TOKEN_MAKER
            tags("Yedora, Grave Gardener") shouldContain IntentTag.RAMP
            tags("Yedora, Grave Gardener") shouldNotContain IntentTag.TOKEN_MAKER
        }

        test("a play permission follows the exiled card and its expiry") {
            tags("Author of Shadows") shouldContain IntentTag.DRAW
            val mist = cardRegistry.requireCard("Primordial Mist").script.activatedAbilities.single()
            CardIntentAnalyzer.analyzeEffect(mist.effect).tags shouldContain IntentTag.IMPULSE
        }

        test("a collection can supply an attachment, keyword counters, or the size of a pump") {
            tags("Heavenly Blademaster") shouldContain IntentTag.EQUIPMENT_RELOCATION
            tags("Kathril, Aspect Warper") shouldContain IntentTag.EVASION_GRANT
            tags("Pako, Arcane Retriever") shouldContain IntentTag.PUMP
        }

        test("a source's recorded object is unavailable if its entry had no creature to return") {
            val name = "Diabolic Servitude"
            val policy = HoldPolicy(IntentCatalog.of(cardRegistry), refuseWastedPayoffs = true)
            fun verdict(buried: String): TimingVerdict {
                val game = scenario().withPlayers().withTurnNumber(5)
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withCardInHand(1, name)
                    .withCardInGraveyard(1, buried)
                    .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
                val player = game.player1Id
                val card = game.state.getZone(player, Zone.HAND).first {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == name
                }
                return policy.verdictFor(game.state, player, name, cast = CastSpell(player, card))
            }
            verdict("Swamp") shouldBe TimingVerdict.NoWindow
            verdict("Craw Wurm") shouldNotBe TimingVerdict.NoWindow
            tags(name) shouldNotContain IntentTag.REMOVAL
            AiReadingAudit.audit(cardRegistry.requireCard(name)).shouldBeEmpty()
        }
    }
}
