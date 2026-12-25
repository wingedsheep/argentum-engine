package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FuneralPyre = card("Funeral Pyre") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target card from a graveyard. Its owner creates a 1/1 white Spirit creature token with flying."

    spell {
        val card = target(TargetFilter.CardInGraveyard)
        effect = Effects.Exile(card) then Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Spirit"),
            keywords = setOf(Keyword.FLYING),
            controller = EffectTarget.PlayerRef(Player.OwnerOf("target card", card)),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d8542f6-ee34-42c6-acd5-07b0c7cc2f63.jpg"
    }
}
