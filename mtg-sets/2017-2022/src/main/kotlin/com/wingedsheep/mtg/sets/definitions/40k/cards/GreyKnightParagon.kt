package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GreyKnightParagon = card("Grey Knight Paragon") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Astartes Knight"
    power = 4
    toughness = 4
    oracleText = "Flash\n" +
        "Rites of Banishment — When this creature enters, destroy target attacking creature. If that " +
        "creature is a Demon, exile it instead."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.AttackingCreature)
        effect = Effects.If(Conditions.TargetMatchesFilter(GameObjectFilter.Any.withSubtype("Demon")), Effects.Exile(t), Effects.Destroy(t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Games Workshop"
        flavorText = "\"Our will shall be our weapons, our faith shall be our armour.\"\n—Canticle of Absolution"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27b29b3f-1f99-4880-8f66-442fa5326150.jpg?1783920946"
    }
}
