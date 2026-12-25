package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CommanderWindowsAiTest : ScenarioTestBase() {
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("the roll for blocks and the retaliation grant both wait for an attack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            fun wasted(name: String, player: Int) = ExpiringGrantWindow.castBuysNothing(
                game.state, if (player == 1) game.player1Id else game.player2Id,
                listOf(cardRegistry.getCard(name)!!.script.spellEffect!!), emptyList(), intents, readBorrows = true
            )
            wasted("Berserker's Frenzy", 1) shouldBe true
            wasted("Hellish Rebuke", 2) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            wasted("Berserker's Frenzy", 1) shouldBe false
            wasted("Hellish Rebuke", 2) shouldBe false
            wasted("Hellish Rebuke", 1) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            wasted("Berserker's Frenzy", 1) shouldBe true
        }

        test("the damage rider and graveyard cast grants share their parent timing") {
            for (name in listOf("Gallifrey Falls // No More", "The Grim Captain's Locker")) {
                val reading = AiReadingAudit.read(cardRegistry.getCard(name)!!)
                reading.flags.none { it.check == AiReadingAudit.Check.TIMING } shouldBe true
            }
        }

        test("a temporary block tax is useful after an attack but before blocks") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val ability = cardRegistry.getCard("War Cadence")!!.script.activatedAbilities.single()
            fun hold() = ExpiringGrantWindow.holds(
                game.state, game.player1Id, ability, intents, refuseUnspendable = true
            )
            hold() shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            hold() shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            hold() shouldBe true
        }

        test("exchanging armies offers a precombat attack but no postcombat damage") {
            val game = scenario().withPlayers().build()
            val spell = cardRegistry.getCard("Reins of Power")!!.script.spellEffect!!
            fun wasted() = ExpiringGrantWindow.castBuysNothing(
                game.state, game.player1Id, listOf(spell), emptyList(), intents, readBorrows = true
            )
            wasted() shouldBe false
            game.advanceToPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            wasted() shouldBe true
        }

        test("a graveyard permission and its exile rider share a timing window") {
            val source = cardRegistry.getCard("Magus of the Will")!!
            val ability = source.script.activatedAbilities.single()
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            fun hold() = ExpiringGrantWindow.holds(
                game.state, game.player1Id, ability, intents, refuseUnspendable = true
            )
            hold() shouldBe false
            game.advanceToPhase(Phase.ENDING, Step.END)
            hold() shouldBe true
            AiReadingAudit.read(source).flags.none { it.check == AiReadingAudit.Check.TIMING } shouldBe true
        }
    }
}
