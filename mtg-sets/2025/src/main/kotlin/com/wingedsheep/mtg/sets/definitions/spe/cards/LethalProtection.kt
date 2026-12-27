package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LethalProtection = card("Lethal Protection") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature. Return up to one target creature card from your graveyard to your hand."

    spell {
        val creature = target(TargetFilter.Creature)
        val card = target(TargetFilter.CreatureInYourGraveyard, optional = true)
        effect = Effects.Destroy(creature) then Effects.ReturnToHandFromGraveyard(card)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Néstor Ossandón Leal"
        flavorText = "Venom's favorite crime was punishment."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d98f0e44-f5c7-4e08-8a4a-d0280f22d132.jpg?1783905372"
    }
}
