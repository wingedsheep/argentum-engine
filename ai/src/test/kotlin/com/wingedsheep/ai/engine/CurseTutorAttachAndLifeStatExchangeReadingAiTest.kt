package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Search your library for a Curse card, put it onto the battlefield attached to target player"
 * (Bitterheart Witch): the target player wears the Curse, so the slot is aimed across the table —
 * the reading the enchanted-player move of Curse of Misfortunes already got. And "exchange your
 * life total with this creature's toughness" (Tree of Redemption) is a life gain for its controller,
 * while the same swap pointed at an opponent's life (Tree of Perdition) is a clock on them.
 *
 * Unread, the Witch's player slot was UNKNOWN and the Trees had no intent at all.
 */
class CurseTutorAttachAndLifeStatExchangeReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")

    init {
        test("the player a tutored Curse is attached to is the one hurt") {
            val witch = card("Bitterheart Witch")
            val trigger = witch.script.triggeredAbilities.single()
            val reqs = listOfNotNull(trigger.targetRequirement) + trigger.additionalTargetRequirements
            TargetPolarityAnalyzer.forRequirements(trigger.effect, reqs, source = witch) shouldBe
                listOf(TargetPolarity.HARMFUL)
            val reading = AiReadingAudit.read(witch)
            withClue("$reading") { reading.readFully shouldBe true }
        }

        test("exchanging your own life with a creature's toughness is life gain") {
            val tree = card("Tree of Redemption")
            CardIntentAnalyzer.analyze(tree).tags shouldContain IntentTag.LIFEGAIN
            AiReadingAudit.read(tree).readFully shouldBe true
        }

        test("exchanging an opponent's life with a creature's toughness aims at the opponent and drains them") {
            val tree = card("Tree of Perdition")
            val ability = tree.script.activatedAbilities.single()
            TargetPolarityAnalyzer.forAbility(tree, ability) shouldBe listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyze(tree).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
            AiReadingAudit.read(tree).readFully shouldBe true
        }
    }
}
