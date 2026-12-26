package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Muzzle = card("Muzzle") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Prevent all damage that would be dealt by enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(PreventDamage(
        appliesTo = EventPattern.DamageEvent(source = GameObjectFilter.Any.attachedToBySource())
    ))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Matt Cavotta"
        flavorText = "Clenched teeth do not bite.\n—Cho-Arrim saying"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b3048ec-bcbf-4a69-b56f-83bbe82b68e5.jpg?1783945978"
    }
}
