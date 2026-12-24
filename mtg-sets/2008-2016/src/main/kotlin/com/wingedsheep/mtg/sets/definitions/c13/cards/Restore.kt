package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Restore = card("Restore") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put target land card from a graveyard onto the battlefield under your control."

    spell {
        val land = target(TargetFilter(GameObjectFilter.Land, zone = Zone.GRAVEYARD))
        effect = Effects.Move(
            land,
            Zone.BATTLEFIELD,
            controllerOverride = EffectTarget.Controller,
            fromZone = Zone.GRAVEYARD,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "167"
        artist = "John Avon"
        flavorText = "\"See, the land itself raises an altar to the ascendancy of nature.\"\n—Mayael the Anima"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8664e35-a0bf-4df7-8530-91d2f7dfcc0a.jpg?1783939656"
    }
}
