package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WinterSoldierRebornAvenger = card("Winter Soldier, Reborn Avenger") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 3
    toughness = 5
    oracleText = "Whenever Winter Soldier attacks, return target creature card with mana value less than or equal " +
        "to Winter Soldier's power from your graveyard to the battlefield. If a Hero enters this way, it " +
        "enters with an additional +1/+1 counter on it."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou().manaValueAtMostDynamic(DynamicAmounts.sourcePower()), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller, fromZone = Zone.GRAVEYARD,
            addCounterType = CounterType.PLUS_ONE_PLUS_ONE, addCounterIf = GameObjectFilter.Any.withSubtype("Hero"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Lucio Parrillo"
        flavorText = "\"There are dangers from my past I can still fight. Maybe that's the path to redemption.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de13b219-a99c-47ef-8b68-d57463cf5de8.jpg?1783903293"
    }
}
