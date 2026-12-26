package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LastStand = card("Last Stand") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Sorcery"
    oracleText = "Target opponent loses 2 life for each Swamp you control. Last Stand deals damage to target " +
        "creature equal to the number of Mountains you control. Create a 1/1 green Saproling creature " +
        "token for each Forest you control. You gain 2 life for each Plains you control. Draw a card for " +
        "each Island you control, then discard that many cards."

    spell {
        val opponent = target(Targets.Opponent)
        val creature = target(TargetFilter.Creature)
        val islands = DynamicAmounts.landsWithSubtype(Subtype.ISLAND)
        effect = Effects.LoseLife(DynamicAmounts.landsWithSubtype(Subtype.SWAMP) * 2, opponent) then
            Effects.DealDamage(DynamicAmounts.landsWithSubtype(Subtype.MOUNTAIN), creature) then
            Effects.CreateToken(
                count = DynamicAmounts.landsWithSubtype(Subtype.FOREST), power = 1, toughness = 1,
                colors = setOf(Color.GREEN), creatureTypes = setOf("Saproling")
            ) then
            Effects.GainLife(DynamicAmounts.landsWithSubtype(Subtype.PLAINS) * 2) then
            Effects.StoreNumber("islands", islands) then
            Effects.DrawCards(DynamicAmounts.storedNumber("islands")) then
            Effects.Discard(DynamicAmounts.storedNumber("islands"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7dc3d054-6266-4ce0-89ed-f8b170794f2e.jpg?1783945333"
    }
}
