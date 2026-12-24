package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.pcy.cards.JolraelEmpressOfBeasts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "All lands target player controls become 3/3 creatures until end of turn" (Jolrael, Empress of
 * Beasts) hands that player a board of bodies, so the AI aims it at itself. Lands turned into 1/1s
 * are as often set up to be killed, and a creature group is a base-P/T set, so neither is a gift.
 */
class GroupAnimatePolarityAiTest : FunSpec({

    fun animator(size: Int, filter: GameObjectFilter) = card("Group animator $size ${filter.description}") {
        manaCost = "{2}{G}"
        typeLine = "Sorcery"
        spell {
            val player = target(Targets.Player)
            effect = Effects.ForEachInGroup(GroupFilter(filter.targetPlayerControls(player))) {
                Effects.BecomeCreature(target = it, power = size, toughness = size)
            }
        }
    }

    fun read(card: CardDefinition) = TargetPolarityAnalyzer.forSpell(card).single()

    test("a player's lands becoming sizeable creatures is a gift to that player") {
        AiReadingAudit.read(JolraelEmpressOfBeasts).readFully shouldBe true
        TargetPolarityAnalyzer.forAbility(JolraelEmpressOfBeasts, JolraelEmpressOfBeasts.script.activatedAbilities.single()) shouldBe
            listOf(TargetPolarity.BENEFICIAL)
        read(animator(3, GameObjectFilter.Land)) shouldBe TargetPolarity.BENEFICIAL
    }

    test("a tiny animate, or one over creatures, is no gift") {
        read(animator(1, GameObjectFilter.Land)) shouldBe TargetPolarity.FLEXIBLE
        (read(animator(3, GameObjectFilter.Creature)) == TargetPolarity.BENEFICIAL) shouldBe false
    }
})
