package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.DeckSynergy
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.CardDefinition
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * Mana only one creature type can spend — Eldrazi Temple's "{T}: Add {C}{C}. Spend this mana only
 * to cast colorless Eldrazi spells or activate abilities of colorless Eldrazi", Myr Reservoir's
 * "…only to cast Myr spells or activate abilities of Myr" — asks the deck for that tribe: with no
 * Eldrazi beside it, Eldrazi Temple is a Wastes. Unread, it carried no synergy at all.
 */
class RestrictedManaTribeSynergyTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.distinctBy { it.name }.associateBy { it.name } }
    fun card(name: String): CardDefinition = byName[name] ?: error("'$name' is not in the corpus")
    fun read(name: String) = SynergyAxes.of(card(name))

    test("tribe-restricted mana asks for the tribe that can spend it") {
        read("Eldrazi Temple").tribesRewarded shouldContain Subtype("Eldrazi")
        read("Myr Reservoir").tribesRewarded shouldContain Subtype("Myr")
    }

    test("Eldrazi Temple is fed by the Eldrazi beside it, not by strangers") {
        fun fed(vararg names: String) = DeckSynergy.fedPayoffs(names.map(::read))
        fed("Eldrazi Temple", "Grizzly Bears", "Grizzly Bears") shouldBe 0.0
        fed("Eldrazi Temple", "It That Betrays", "Hand of Emrakul") shouldBeGreaterThan 0.0
    }
})
