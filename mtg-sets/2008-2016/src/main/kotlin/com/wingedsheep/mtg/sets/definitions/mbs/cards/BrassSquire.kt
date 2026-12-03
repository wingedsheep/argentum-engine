package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Brass Squire
 * {3}
 * Artifact Creature — Myr
 * 1/3
 * {T}: Attach target Equipment you control to target creature you control.
 */
val BrassSquire = card("Brass Squire") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    power = 1
    toughness = 3
    oracleText = "{T}: Attach target Equipment you control to target creature you control."

    activatedAbility {
        cost = Costs.Tap
        val equipment = target(TargetFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT).youControl()))
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachTargetEquipmentToCreature(equipment, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "Ryan Pancoast"
        flavorText = "\"I admire it. Few pull off pluck and subservience at the same time.\"\n—Ezuri, renegade leader"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37928b90-ab31-4c73-99b2-fe31feb2afea.jpg"
    }
}
