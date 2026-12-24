package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val CrystalChimes = card("Crystal Chimes") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}, Sacrifice this artifact: Return all enchantment cards from your graveyard to your hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            toHand(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Enchantment)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "292"
        artist = "Donato Giancola"
        flavorText = "As Serra was to learn, the peace and sanctity of her realm were as fragile as glass."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5d03d54-7aa4-4586-bb4b-8a5d269fe289.jpg?1783946307"
    }
}
