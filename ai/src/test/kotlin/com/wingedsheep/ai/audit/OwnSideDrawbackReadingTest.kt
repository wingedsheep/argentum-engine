package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Drawbacks that hand the other side something: Goblin Guide's attack trigger puts the defending
 * player's top land into *their* hand, and Ruinous Minotaur's damage trigger makes its controller
 * sacrifice a land. Neither is ours to aim or time, so both need no intent — and neither may read
 * as what the same effect means pointed the other way: card selection into our hand (Impulse), or
 * an edict (Diabolic Edict).
 */
class OwnSideDrawbackReadingTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun card(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("an opponent's top card put into their own hand is a drawback, not our card selection") {
        val guide = card("Goblin Guide")
        AiReadingAudit.read(guide).readFully shouldBe true
        CardIntentAnalyzer.analyze(guide).selectsIntoHand shouldBe false
        withClue("our own library top into our hand stays card selection") {
            CardIntentAnalyzer.analyze(card("Impulse")).selectsIntoHand shouldBe true
        }
    }

    test("its controller sacrificing a land is a drawback, not removal") {
        val minotaur = card("Ruinous Minotaur")
        AiReadingAudit.read(minotaur).readFully shouldBe true
        CardIntentAnalyzer.analyze(minotaur).tags shouldNotContain IntentTag.REMOVAL
        withClue("an edict aimed at an opponent stays removal") {
            CardIntentAnalyzer.analyze(card("Diabolic Edict")).tags shouldContain IntentTag.REMOVAL
        }
        // Inside a loop over players `you` is the player visited, so a sacrifice aimed at it there
        // is an edict on each opponent visited.
        listOf("Season of Loss", "Momentum Breaker").forEach { name ->
            withClue("$name's per-player sacrifice stays removal") {
                CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.REMOVAL
            }
        }
    }
})
