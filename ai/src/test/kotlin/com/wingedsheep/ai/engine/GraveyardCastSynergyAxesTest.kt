package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.afr.cards.WizardsSpellbook
import com.wingedsheep.mtg.sets.definitions.fra.cards.UldarosTheorix
import com.wingedsheep.mtg.sets.definitions.gtc.cards.DiluvianPrimordial
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

class GraveyardCastSynergyAxesTest : FunSpec({
    test("casting targeted instants and sorceries feeds spell payoffs") {
        SynergyAxes.of(DiluvianPrimordial).feeds shouldContain SynergyAxis.SPELLS
    }

    test("casting a copy of the targeted instant or sorcery also feeds spell payoffs") {
        SynergyAxes.of(WizardsSpellbook).feeds shouldContain SynergyAxis.SPELLS
    }

    test("an unrestricted nonland pool need not contain an instant or sorcery") {
        SynergyAxes.of(UldarosTheorix).feeds shouldNotContain SynergyAxis.SPELLS
    }
})
