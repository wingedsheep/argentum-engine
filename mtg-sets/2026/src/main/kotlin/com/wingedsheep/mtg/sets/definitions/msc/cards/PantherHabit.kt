package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PantherHabit = card("Panther Habit") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "If equipped creature would be dealt damage, prevent that damage and put that many +1/+1 counters " +
        "on it.\n" +
        "Equip {2}"

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Object(GameObjectFilter.Creature.attachedToBySource())),
            onPrevented = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.preventedDamage(), EffectTarget.EquippedCreature)
        )
    )

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Smirtouille"
        flavorText = "No mere costume, the mantle of the Panther is not a prize to be won. It is a legacy to be earned."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/111f2e18-43b7-4a80-b53a-ed1cc14e500d.jpg?1783903257"
    }
}
