package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val LucidDreams = card("Lucid Dreams") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw X cards, where X is the number of card types among cards in your graveyard."

    spell {
        effect = Effects.DrawCards(DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).distinctTypes())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Nils Hamm"
        flavorText = "Never be afraid to look where others can't—or won't."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98aeda3d-3741-4b80-bfef-63bcc599d75b.jpg?1783926875"
        ruling("2021-06-18", "Card types that can appear on cards in a graveyard include artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Vedalken and Wizard are subtypes, not card types.")
        ruling("2021-06-18", "A card can have more than one type. For example, an artifact creature in your graveyard counts as both types for Lucid Dreams' effect.")
        ruling("2021-06-18", "Lucid Dreams is still on the stack and not in your graveyard as you calculate the value of X.")
    }
}
