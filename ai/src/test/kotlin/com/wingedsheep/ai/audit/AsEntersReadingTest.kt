package com.wingedsheep.ai.audit

import com.wingedsheep.ai.audit.AiReadingAudit.AbilityKind
import com.wingedsheep.ai.audit.AiReadingAudit.Check
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

/**
 * "As this enters, …" ([OnEnterRun]) is an ability the audit asks about, under its own
 * [AbilityKind.AS_ENTERS]. Before, nothing asked: an unread one left the card looking fully read.
 */
class AsEntersReadingTest : FunSpec({
    val cards = MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name }
    fun card(name: String) = cards.getValue(name)
    fun asEnters(card: CardDefinition) = AiReadingAudit.read(card).abilities.filter { it.ability.kind == AbilityKind.AS_ENTERS }

    test("an as-enters replacement is listed as its own ability, between the spell and the triggers") {
        val splendor = AiReadingAudit.read(card("Sigarda's Splendor"))
        splendor.abilities.map { it.ability.kind } shouldBe
            listOf(AbilityKind.AS_ENTERS, AbilityKind.TRIGGERED, AbilityKind.TRIGGERED)
        splendor.abilities.first().ability.title shouldBe "As it enters 1"
        splendor.abilities.first().ability.text shouldContain "As this permanent enters"
    }

    test("an as-enters effect nothing reads is flagged") {
        val ixidron = card("Ixidron")
        val unread = ixidron.copy(
            script = ixidron.script.copy(
                replacementEffects = listOf(OnEnterRun(GiveControlToTargetPlayerEffect(EffectTarget.EnchantedCreature, EffectTarget.Controller))),
            ),
        )
        asEnters(unread).single().findings.single { !it.read }.check shouldBe Check.INTENT
        asEnters(ixidron).single().readFully shouldBe true
    }

    test("the price of an unrevealed card, unpaid life or an unbeheld card reads as needing no intent") {
        for (name in listOf(
            "Auntie's Hovel", "Fortified Beachhead", "Temple of the Dragon Queen", "Theorist's Sanctum",
            "Multiversal Passage", "Mariposa Military Base", "Nameless Race", "Wood Elemental", "Shimatsu the Bloodcloaked",
        )) withClue(name) {
            asEnters(card(name)).single().readFully shouldBe true
            AiReadingAudit.audit(card(name)).shouldBeEmpty()
        }
    }

    test("bookkeeping another ability reads back, and a day/night designation, read as needing no intent") {
        for (name in listOf("Sigarda's Splendor", "Firmament Sage", "The Celestus")) withClue(name) {
            AiReadingAudit.audit(card(name)).shouldBeEmpty()
        }
    }

    test("a behold is read as what it pays off, as it enters and on a trigger") {
        asEnters(card("Dragon's Disciple")).single().readFully shouldBe true
        // "You may behold a Dragon. If you do, create a Treasure token."
        val treasure = AiReadingAudit.read(card("Sarkhan, Dragon Ascendant")).abilities
            .first { it.ability.kind == AbilityKind.TRIGGERED }
        treasure.findings.filter { it.check == Check.INTENT }.single().reason shouldContain "knows what it's for"
    }

    test("an emblem opening the card's own exile pile is read with the abilities that fill it") {
        val valki = AiReadingAudit.read(card("Valki, God of Lies"))
        valki.abilities.filter { it.ability.kind == AbilityKind.AS_ENTERS } shouldHaveSize 1
        withClue(valki.flags) { valki.readFully shouldBe true }
    }
})
