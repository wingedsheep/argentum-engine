package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.CombatReach
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class TemporaryShieldWindowTest : ScenarioTestBase() {
    private val intents by lazy { IntentCatalog.of(cardRegistry) }
    private val policy by lazy { HoldPolicy(intents, refuseWastedPayoffs = true, refuseUnspendableGrants = true) }

    init {
        test("protection from colorless or a chosen color can change a fight") {
            val ability = cardRegistry.requireCard("Giver of Runes").script.activatedAbilities.single()
            CombatReach.of(ability) shouldContain CombatReach.FIGHT
        }

        test("shroud for the player waits for something targeting that player") {
            val name = "Gilded Light"
            for (targetPlayer in listOf(false, true)) {
                val game = scenario().withPlayers().withActivePlayer(2)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, name)
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withCardInHand(2, "Lightning Bolt")
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .withCardInLibrary(2, "Mountain")
                    .build().advanceToPriority(2, Step.PRECOMBAT_MAIN)
                val cast = CastSpell(game.player1Id, game.findCardsInHand(1, name).first())
                fun verdict() = policy.verdictFor(game.state, game.player1Id, name, cast = cast)
                verdict() shouldBe TimingVerdict.NoWindow
                if (targetPlayer) {
                    game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
                    verdict() shouldNotBe TimingVerdict.NoWindow
                } else {
                    game.castSpell(2, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                    verdict() shouldBe TimingVerdict.NoWindow
                }
            }
        }

        test("silencing each opponent has a window before their main phase and expires at cleanup") {
            val name = "Ranger-Captain of Eos"
            val ability = cardRegistry.requireCard(name).script.activatedAbilities.single()
            fun verdict(step: Step): TimingVerdict {
                val game = scenario().withPlayers().withTurnNumber(6).withActivePlayer(2)
                    .withCardOnBattlefield(1, name)
                    .withCardInHand(2, "Lightning Bolt")
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .withCardInLibrary(2, "Mountain")
                    .inPhase(step.phase, step)
                    .build().advanceToPriority(1, step)
                val activate = ActivateAbility(game.player1Id, game.findPermanent(name)!!, ability.id)
                return policy.verdictFor(game.state, game.player1Id, name, activation = activate)
            }
            verdict(Step.UPKEEP) shouldNotBe TimingVerdict.NoWindow
            verdict(Step.END) shouldBe TimingVerdict.NoWindow
        }

        test("the audit and intent reader agree on each shield") {
            for ((name, tag) in mapOf(
                "Giver of Runes" to IntentTag.PROTECTION,
                "Gilded Light" to IntentTag.PROTECTION,
                "Ranger-Captain of Eos" to IntentTag.CAST_BAN,
            )) {
                val card = cardRegistry.requireCard(name)
                val reading = AiReadingAudit.read(card)
                withClue("$name: $reading") {
                    CardIntentAnalyzer.analyze(card).tags shouldContain tag
                    reading.readFully shouldBe true
                }
            }
        }
    }
}
