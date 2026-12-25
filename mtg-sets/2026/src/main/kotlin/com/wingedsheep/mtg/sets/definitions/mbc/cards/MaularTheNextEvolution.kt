package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CommanderDeckRule
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MaularTheNextEvolution = card("Maular, the Next Evolution") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Dinosaur Mutant"
    power = 10
    toughness = 10
    oracleText = "Rulebreaker — A deck with this commander can have creature cards with mana value 7 or greater of " +
        "any color identity and any basic land cards.\n" +
        "Whenever a creature you control with mana value 7 or greater attacks, double its power and " +
        "toughness until end of turn."

    commanderDeckRule = CommanderDeckRule(offIdentity = GameObjectFilter.BasicLand or GameObjectFilter.Creature.manaValueAtLeast(7))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().manaValueAtLeast(7)).attacks()
        effect = Effects.ModifyStats(DynamicAmounts.powerOf(EffectTarget.TriggeringEntity), DynamicAmounts.toughnessOf(EffectTarget.TriggeringEntity), EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Jesper Ejsing"
        flavorText = "An unnatural ruler for the natural world."
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac8d307f-5340-4419-95b4-b0ca09f9fd89.jpg?1792740003"
    }
}
