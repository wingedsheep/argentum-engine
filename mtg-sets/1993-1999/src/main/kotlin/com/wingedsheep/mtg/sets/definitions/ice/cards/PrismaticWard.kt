package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PrismaticWard = card("Prismatic Ward") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As this Aura enters, choose a color.\n" +
        "Prevent all damage that would be dealt to enchanted creature by sources of the chosen color."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))
    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.EnchantedCreature,
                source = GameObjectFilter.Any.sharingChosenColorWithSource()
            )
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Allen Williams"
        flavorText = "\"These, of all spells, must have common components I can isolate and use.\"\n—Halvor Arensson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f8b50fd-3d1d-4ea8-a3c7-98ca7a8a455e.jpg?1783947521"
    }
}
