package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FieldSurgeon = card("Field Surgeon") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Tap an untapped creature you control: Prevent the next 1 damage that would be dealt to target " +
        "creature this turn."

    activatedAbility {
        cost = Costs.TapPermanents(count = 1, filter = GameObjectFilter.Creature)
        val t = target(TargetFilter.Creature)
        effect = Effects.PreventNextDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Heather Hudson"
        flavorText = "Commanders order soldiers to attack. Field surgeons order them to heal. Both are obeyed without question."
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb830403-0832-47f7-b4b4-4f241f1b9112.jpg?1783946085"
    }
}
