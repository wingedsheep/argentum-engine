package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Revive
 * {1}{G}
 * Sorcery
 * Return target green card from your graveyard to your hand.
 */
val Revive = card("Revive") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Return target green card from your graveyard to your hand."
    spell {
        val t = target(TargetFilter.CardInGraveyard.withColor(Color.GREEN).ownedByYou())
        effect = Effects.Move(t, Zone.HAND)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "262"
        artist = "Matthew D. Wilson"
        flavorText = "Gerrard's heart ached, recalling the living wreath Mirri laid for her dead kin. No such memorial was left for her in Rath."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b19b453-8393-424d-9578-3ab568c92882.jpg"
    }
}
