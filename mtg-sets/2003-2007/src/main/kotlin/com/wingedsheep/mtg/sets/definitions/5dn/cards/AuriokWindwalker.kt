package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AuriokWindwalker = card("Auriok Windwalker") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "{T}: Attach target Equipment you control to target creature you control."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Tap
        val equipment = target(TargetFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT).youControl()))
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachTargetEquipmentToCreature(equipment, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Jeremy Jarvis"
        flavorText = "Each generation, a handful of Auriok girls are allowed to visit the Cave of Light. They return riding the wind and brandishing steel."
        imageUri = "https://cards.scryfall.io/normal/front/4/3/4315d060-9858-405c-a442-c7a278134f00.jpg?1783944411"
    }
}
