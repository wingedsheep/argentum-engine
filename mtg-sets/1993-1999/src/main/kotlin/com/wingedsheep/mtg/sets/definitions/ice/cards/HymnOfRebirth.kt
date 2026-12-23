package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HymnOfRebirth = card("Hymn of Rebirth") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Sorcery"
    oracleText = "Put target creature card from a graveyard onto the battlefield under your control."

    spell {
        val creature = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.PutOntoBattlefieldFromGraveyard(creature, underYourControl = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "295"
        artist = "Richard Kane Ferguson"
        flavorText = "\"There will come soft rains, and spring shall be amongst us, a welcome friend.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61d0f2f2-f6e2-4b8a-8418-10b17c5e0ea9.jpg?1783947465"
    }
}
