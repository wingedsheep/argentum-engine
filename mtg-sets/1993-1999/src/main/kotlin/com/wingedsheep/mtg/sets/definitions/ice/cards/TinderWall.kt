package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TinderWall = card("Tinder Wall") {
    manaCost = "{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Plant Wall"
    power = 0
    toughness = 3
    oracleText = "Defender (This creature can't attack.)\n" +
        "Sacrifice this creature: Add {R}{R}.\n" +
        "{R}, Sacrifice this creature: It deals 2 damage to target creature it's blocking."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.AddMana(Color.RED, 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.SacrificeSelf)
        val attacker = target(TargetFilter.Creature.blockedBySource())
        effect = Effects.DealDamage(2, attacker)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "270"
        artist = "Rick Emond"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a7c6489-21e9-4b86-a54a-b1e2f1fce318.jpg?1783947471"
    }
}
