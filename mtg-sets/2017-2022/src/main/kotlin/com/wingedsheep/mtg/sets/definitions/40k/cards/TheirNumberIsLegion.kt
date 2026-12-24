package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.references.Player

val TheirNumberIsLegion = card("Their Number Is Legion") {
    manaCost = "{X}{B}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Create X tapped 2/2 black Necron Warrior artifact creature tokens, then you gain life equal to " +
        "the number of artifacts you control. Exile Their Number Is Legion.\n" +
        "You may cast this card from your graveyard."

    spell {
        selfExile()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = DynamicAmounts.xValue(),
            creatureTypes = setOf("Necron", "Warrior"),
            colors = setOf(Color.BLACK),
            artifactToken = true, tapped = true,
            imageUri = "https://cards.scryfall.io/normal/front/0/b/0b7f1064-04aa-4b32-adc5-f7733e056287.jpg?1783920661"
        ) then
            Effects.GainLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count())
    }

    staticAbility {
        ability = MayCastSelfFromZones(zones = listOf(Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79641b49-faa5-44f0-9197-e693c5f52bdb.jpg?1783920902"
        ruling("2022-10-07", "You must still pay its normal cost and follow all normal timing rules when casting Their Number is Legion from your graveyard using the permission granted by its last ability.")
    }
}
