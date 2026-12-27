package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val UnlivingPsychopath = card("Unliving Psychopath") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Assassin"
    power = 0
    toughness = 4
    oracleText = "{B}: This creature gets +1/-1 until end of turn.\n" +
        "{B}, {T}: Destroy target creature with power less than this creature's power."

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ModifyStats(1, -1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Creature.compareNumericProperty(
            CardNumericProperty.POWER, ComparisonOperator.LT, DynamicAmounts.sourcePower()
        )))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Greg Staples"
        flavorText = "\"The victim bears the marks of the 'Ktozok Impaler'. . . but he was executed years ago!\"\n—Gorev Hadszak, Wojek investigator"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/694bbf39-fd66-4ff4-9cc3-ec75b1fb3a51.jpg?1783943424"
        ruling("2006-05-01", "The creature must have less power than Unliving Psychopath both when the ability is activated and when it resolves.")
    }
}
