package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Inviolability = card("Inviolability") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Prevent all damage that would be dealt to enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(PreventDamage(
        appliesTo = EventPattern.DamageEvent(recipient = Recipient.Object(GameObjectFilter.Any.attachedToBySource()))
    ))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "DiTerlizzi"
        flavorText = "A soldier's faith is magic strong enough to protect against any blade."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ece8504-389a-43e3-b178-7067722c4b75.jpg?1783945980"
    }
}
