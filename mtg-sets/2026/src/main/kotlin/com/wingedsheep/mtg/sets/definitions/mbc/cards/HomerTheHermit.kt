package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val HomerTheHermit = card("Homer, the Hermit") {
    manaCost = "{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Crab Druid"
    power = 0
    toughness = 9
    oracleText = "Landfall — Whenever a land you control enters, any number of target players each mill X cards, " +
        "where X is twice the number of Crabs, Lobsters, Nautiluses, Starfish, and/or Trilobites you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        targets(TargetPlayer(unlimited = true, optional = true))
        effect = Effects.ForEachTarget(Patterns.Library.mill(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withAnySubtype(
                "Crab", "Lobster", "Nautilus", "Starfish", "Trilobite"
            )).count() * 2,
            EffectTarget.ContextTarget(0)
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Christina Kraus"
        flavorText = "He requires no destination, just a direction—a welcome respite for the weary traveler upon the sea floor."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9934129-11b4-4e91-b81c-9d8e5bb14523.jpg?1792741651"
    }
}
