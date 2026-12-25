package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TreacherousLink = card("Treacherous Link") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "All damage that would be dealt to enchanted creature is dealt to its controller instead."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(
        RedirectDamage(
            redirectTo = EffectTarget.TargetController,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.EnchantedCreature)
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Carl Critchlow"
        flavorText = "\"You cannot possibly know the toll your alliances will exact from you.\"\n—Barrin, to Urza"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e5f8581-411b-4403-9c3a-3cf2156f6779.jpg?1783946238"
    }
}
