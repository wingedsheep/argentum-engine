package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class HomelandsReadingTest : FunSpec({
    val cards by lazy { MtgSetCatalog.requireByCode("HML").cards.associateBy { it.name } }

    fun spell(name: String) = TargetPolarityAnalyzer.forSpell(cards.getValue(name)).single()
    fun activation(name: String): TargetPolarity {
        val card = cards.getValue(name)
        return TargetPolarityAnalyzer.forAbility(card, card.activatedAbilities.single()).single()
    }

    test("both outcomes of the opponent's choice hurt the creatures picked for Retribution") {
        spell("Retribution") shouldBe TargetPolarity.HARMFUL
    }

    test("the Aura's host suffers when the counters run out or the host leaves play") {
        spell("Orcish Mine") shouldBe TargetPolarity.HARMFUL
        spell("Funeral March") shouldBe TargetPolarity.HARMFUL
    }

    test("a poison exchange or a tap or untap choice can work for either side") {
        spell("Leeches") shouldBe TargetPolarity.FLEXIBLE
        spell("Chain Stasis") shouldBe TargetPolarity.FLEXIBLE
    }

    test("permission and protection help their targets while delayed damage hurts") {
        activation("Autumn Willow") shouldBe TargetPolarity.BENEFICIAL
        activation("Samite Alchemist") shouldBe TargetPolarity.BENEFICIAL
        activation("Soraya the Falconer") shouldBe TargetPolarity.BENEFICIAL
        activation("Dwarven Sea Clan") shouldBe TargetPolarity.HARMFUL
    }

    test("the AI understands the set's abilities including temporary banding") {
        cards.values.flatMap { card -> AiReadingAudit.audit(card).map { card.name to it } } shouldBe emptyList()
    }
})
