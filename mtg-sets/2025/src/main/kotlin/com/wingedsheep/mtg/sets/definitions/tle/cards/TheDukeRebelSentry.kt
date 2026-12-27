package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheDukeRebelSentry = card("The Duke, Rebel Sentry") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Rebel Ally"
    power = 0
    toughness = 1
    oracleText = "The Duke enters with a +1/+1 counter on him.\n" +
        "{T}, Remove a counter from The Duke: Put a +1/+1 counter on another target creature you control. " +
        "It gains hexproof until end of turn. (It can't be the target of spells or abilities your opponents " +
        "control.)"

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 1))

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(null))
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then Effects.GrantKeyword(Keyword.HEXPROOF, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Logan Feliciano"
        flavorText = "A royal pain in the Fire Nation's backside."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd9d91a8-7315-4355-af99-941f3cf7398c.jpg?1783904836"
    }
}
