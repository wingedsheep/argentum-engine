package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private const val offerText =
    "Tempting offer — Put a +1/+1 counter on each creature you control. Each opponent may put a +1/+1 " +
        "counter on each creature they control. For each opponent who does, put a +1/+1 counter on each " +
        "creature you control."

val TemptWithGlory = card("Tempt with Glory") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = offerText

    spell {
        effect = Patterns.Mechanic.temptingOffer(
            offer = Effects.ForEachInGroup(
                GroupFilter.AllCreaturesYouControl,
                Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity),
            ),
            description = offerText,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Michael Komarck"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/190bcef2-c819-4da7-9b8d-d14b87ab9f66.jpg?1783939687"
        ruling("2013-10-17", "After each opponent has decided, the effect happens simultaneously for each one who accepted the offer. Then, the effect happens again for you a number of times equal to the number of opponents who accepted.")
        ruling("2013-10-17", "Your opponents decide in turn order whether or not they accept the offer, starting with the opponent on your left. Each opponent will know the decisions of previous opponents in turn order when making their decision.")
    }
}
