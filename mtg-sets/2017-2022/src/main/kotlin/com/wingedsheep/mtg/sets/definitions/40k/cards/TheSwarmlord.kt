package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TheSwarmlord = card("The Swarmlord") {
    manaCost = "{3}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Tyranid"
    power = 5
    toughness = 5
    oracleText = "Rapid Regeneration — The Swarmlord enters with two +1/+1 counters on it for each time you've cast " +
        "your commander from the command zone this game.\n" +
        "Xenos Cunning — Whenever a creature you control with a counter on it dies, draw a card."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.commanderCastCount() * 2))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withAnyCounter()).dies()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5c4077c-604e-4e8a-b448-0807849040ca.jpg?1783920951"
    }
}
