package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "When this creature leaves the battlefield, return the exiled card to its owner's hand"
 * (Tidehollow Sculler): the pile only ever holds a card taken from an opponent's
 * hand, so handing it back is the release that ends the entry's discard — it needs no intent, and is
 * never card advantage for us. A pile of our own cards returned to hand is not that release.
 */
class OpponentPileReleaseReadingTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun named(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("returning an opponent's exiled hand card reads fully, and is not recursion") {
        val card = named("Tidehollow Sculler")
        AiReadingAudit.read(card).readFully shouldBe true
        CardIntentAnalyzer.stashesOpponentsCards(listOf(card.script)) shouldBe true
        val tags = CardIntentAnalyzer.analyze(card).tags
        tags shouldContain IntentTag.DISCARD
        tags shouldNotContain IntentTag.RECURSION
    }

    test("a hand card exiled until the creature leaves is hand disruption, not removal") {
        for (name in listOf("Deep-Cavern Bat", "Brain Maggot", "Kitesail Freebooter")) {
            val card = named(name)
            AiReadingAudit.read(card).readFully shouldBe true
            val tags = CardIntentAnalyzer.analyze(card).tags
            tags shouldContain IntentTag.DISCARD
            tags shouldNotContain IntentTag.REMOVAL
            tags shouldNotContain IntentTag.EXILE_REMOVAL
        }
    }

    test("a pile filled from our own library is not an opponent's pile") {
        val stash = card("Own Library Stash Probe") {
            manaCost = "{3}"
            typeLine = "Artifact Creature — Construct"
            power = 2
            toughness = 2
            triggeredAbility {
                trigger = Triggers.self.enters()
                effect = Effects.Pipeline {
                    val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You))
                    val chosen = chooseUpTo(1, from = library, chooser = Chooser.Controller, prompt = "Exile a card")
                    exile(chosen, Player.You, linkToSource = true)
                }
            }
            triggeredAbility {
                trigger = Triggers.self.leaves()
                effect = Effects.ReturnLinkedExileToHand()
            }
        }
        CardIntentAnalyzer.stashesOpponentsCards(listOf(stash.script)) shouldBe false
    }
})
