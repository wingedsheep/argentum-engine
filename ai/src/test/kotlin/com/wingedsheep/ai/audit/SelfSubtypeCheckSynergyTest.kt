package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.Subtype
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain

/**
 * "If this creature is a Spirit, it becomes a Kithkin Spirit Warrior" checks the card's own types
 * (`Conditions.SourceHasSubtype` = `EntityMatches(Self, …)`): Figure of Destiny climbs its own
 * chain, so its draft synergy must not ask the deck for Spirits or Warriors. Its animations still
 * make it feed those tribes.
 */
class SelfSubtypeCheckSynergyTest : FunSpec({

    fun card(name: String) = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == name }

    test("Figure of Destiny asks for no tribe but feeds the ones it becomes") {
        val profile = SynergyAxes.of(card("Figure of Destiny"))
        profile.tribesRewarded.shouldBeEmpty()
        profile.tribes shouldContain Subtype.SPIRIT
        profile.tribes shouldContain Subtype.WARRIOR
    }

    test("a lord naming a tribe still asks for it") {
        SynergyAxes.of(card("Goblin King")).tribesRewarded shouldContain Subtype.GOBLIN
    }
})
