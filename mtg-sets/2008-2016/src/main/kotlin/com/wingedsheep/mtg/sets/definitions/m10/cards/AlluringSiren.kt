package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Alluring Siren — Magic 2010 #43 (canonical printing)
 * {1}{U} · Creature — Siren · 1/1
 *
 * {T}: Target creature an opponent controls attacks you this turn if able.
 */
val AlluringSiren = card("Alluring Siren") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Siren"
    power = 1
    toughness = 1
    oracleText = "{T}: Target creature an opponent controls attacks you this turn if able."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.MarkMustAttackThisTurn(creature, defender = EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "Chippy"
        flavorText = "\"The ground polluted floats with human gore,\nAnd human carnage taints the dreadful shore\n" +
            "Fly swift the dangerous coast: let every ear\nBe stopp'd against the song! 'tis death to hear!\"\n" +
            "—Homer, *The Odyssey*, trans. Pope"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df4e1cc3-4e47-4eff-9047-c6d1cc84d635.jpg?1783942395"
        ruling(
            "2009-10-01",
            "After the ability resolves, the targeted creature attacks you only if it's able to do so as that turn's " +
                "declare attackers step begins. If, at that time, the creature is tapped, is affected by a spell or " +
                "ability that says it can't attack, or is affected by \"summoning sickness,\" it can't attack. If " +
                "there's a cost associated with having that creature attack, its controller isn't forced to pay that " +
                "cost, so the creature doesn't have to attack in that case either."
        )
        ruling(
            "2009-10-01",
            "If the targeted creature would be able to attack either you or a planeswalker you control, it must " +
                "attack you, not the planeswalker."
        )
        ruling(
            "2009-10-01",
            "Activating the ability during your opponent's turn after attackers have been declared will have no " +
                "effect. The same is true if you activate the ability during your own turn."
        )
    }
}
