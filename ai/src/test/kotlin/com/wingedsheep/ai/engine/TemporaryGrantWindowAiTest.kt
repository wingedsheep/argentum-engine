package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TemporaryGrantWindowAiTest : ScenarioTestBase() {
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        for ((source, target) in listOf(
            "Balduvian Conjurer" to "Snow-Covered Forest",
            "Barbarian Guides" to "Grizzly Bears",
            "Bone Shaman" to null
        )) {
            test("$source can still affect combat before attacks and expires after combat") {
                val card = cardRegistry.getCard(source)!!
                val ability = card.script.activatedAbilities.single()
                AiReadingAudit.read(card).flags.none { it.check == AiReadingAudit.Check.TIMING } shouldBe true
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, source)
                    .withCardOnBattlefield(1, "Snow-Covered Forest")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Snow-Covered Island")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
                val targets = target?.let { listOf(ChosenTarget.Permanent(game.findPermanent(it)!!)) }.orEmpty()
                val activation = ActivateAbility(game.player1Id, game.findPermanent(source)!!, ability.id, targets)
                fun holds() = ExpiringGrantWindow.holds(
                    game.state, game.player1Id, ability, intents, activation,
                    deferToLaterWindow = false, refuseUnspendable = true
                )
                holds() shouldBe false
                game.advanceToPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                holds() shouldBe true
            }
        }

        test("a land animation beside a draw and a team evasion spell miss their window after combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            val animation = cardRegistry.getCard("Vivify")!!.script.spellEffect!!
            ExpiringGrantWindow.readsCantripLever(animation) shouldBe true
            ExpiringGrantWindow.cantripLeverBuysNothing(
                game.state, game.player1Id, listOf(animation),
                listOf(ChosenTarget.Permanent(game.findPermanent("Forest")!!)), intents, fightMustBeOn = true
            ) shouldBe true
            val evasion = cardRegistry.getCard("Demoralize")!!.script.spellEffect!!
            ExpiringGrantWindow.castBuysNothing(
                game.state, game.player1Id, listOf(evasion), emptyList(), intents
            ) shouldBe true
        }

        test("a free untap beside haste still readies a tapped creature after combat") {
            val card = cardRegistry.getCard("Touch of Vitae")!!
            val effect = card.script.spellEffect!!
            ExpiringGrantWindow.readsCantripLever(effect) shouldBe true
            AiReadingAudit.read(card).flags.none { it.check == AiReadingAudit.Check.TIMING } shouldBe true
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardOnBattlefield(1, "Savannah Lions")
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            fun wastedOn(name: String) = ExpiringGrantWindow.cantripLeverBuysNothing(
                game.state, game.player1Id, listOf(effect),
                listOf(ChosenTarget.Permanent(game.findPermanent(name)!!)), intents, fightMustBeOn = true
            )
            wastedOn("Grizzly Bears") shouldBe false
            wastedOn("Savannah Lions") shouldBe true
        }
    }
}
