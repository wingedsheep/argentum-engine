package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RapidDecay = card("Rapid Decay") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Exile up to three target cards from a single graveyard.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}"))

    spell {
        val chosen = targets(TargetFilter.CardInGraveyard, count = 3, minCount = 0, sameOwner = true)
        effect = Effects.ForEachTargetOf(chosen, Effects.Exile(EffectTarget.IterationEntity, fromZone = Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Chippy"
        flavorText = "The grave robbers arrived the day after the burial. They were a day too late."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1678d911-1456-4631-a2f4-d7de4906644b.jpg?1783946072"
        ruling("2004-10-04", "You pick the cards during announcement. If any are not there on resolution, any others that are there are still affected.")
    }
}
