package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class VoteAndPermissionReadingAiTest : ScenarioTestBase() {
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("goading a target, granting extra blocks, and controlling votes have a known side or window") {
            for (name in listOf("Jeering Homunculus", "Goblin Racketeer", "Valor Made Real", "Illusion of Choice")) {
                val reading = AiReadingAudit.read(cardRegistry.requireCard(name))
                withClue(reading.toString()) { reading.readFully shouldBe true }
            }
            intents.spellTargetPolarities("Valor Made Real") shouldBe listOf(TargetPolarity.BENEFICIAL)
        }

        test("read the payoff of a conditional destroy, a tracked blink and a sideboard permission") {
            for ((name, tag) in listOf(
                "Deadly Designs" to IntentTag.REMOVAL,
                "Kaya, Ghost Assassin" to IntentTag.PROTECTION,
                "Sovereign's Realm" to IntentTag.IMPULSE,
            )) {
                val reading = AiReadingAudit.read(cardRegistry.requireCard(name))
                withClue(reading.toString()) { reading.readFully shouldBe true }
                withClue(name) { intents.forName(name)!!.tags shouldContain tag }
            }
        }

        test("recognize a granted mana ability, chosen mana value lock and increased hand size") {
            intents.forName("Worldknit")!!.tags shouldContain IntentTag.RAMP
            intents.forName("Secrets of Paradise")!!.tags shouldContain IntentTag.RAMP
            intents.forName("Sanctum Prelate")!!.tags shouldContain IntentTag.CAST_BAN
            intents.forName("Minamo Scrollkeeper")!!.tags shouldContain IntentTag.NO_HAND_SIZE_LIMIT
        }
    }
}
