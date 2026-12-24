package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GripOfPhyresis = card("Grip of Phyresis") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Gain control of target Equipment, then create a 0/0 black Phyrexian Germ creature token and " +
        "attach that Equipment to it."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT)))
        effect = Effects.GainControl(t) then
            Effects.CreateToken(
                power = 0,
                toughness = 0,
                colors = setOf(Color.BLACK),
                creatureTypes = setOf("Phyrexian", "Germ"),
                imageUri = "https://cards.scryfall.io/normal/front/d/1/d197efaf-4c60-460a-81d2-651e2914b82b.jpg?1783937013",
            ) then
            Effects.AttachTargetEquipmentToCreature(t, CollectionSlot.CreatedTokens.asTarget)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Lake Hurwitz"
        flavorText = "\"Even your blade knows who will triumph here.\"\n—Atraxa, Praetors' Voice"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d523ec16-46d0-4f80-8df4-30c6c32f3386.jpg?1783937089"
        ruling("2016-11-08", "If the Equipment doesn’t provide a toughness boost, your Germ token will have 0 toughness and die. You’ll still control the Equipment.")
        ruling("2016-11-08", "The Germ token exists on the battlefield as a 0/0 for a brief moment before the Equipment becomes attached to it. Abilities that trigger when a creature enters the battlefield will trigger based on its natural characteristics, not the characteristics it has immediately after becoming equipped.")
    }
}
