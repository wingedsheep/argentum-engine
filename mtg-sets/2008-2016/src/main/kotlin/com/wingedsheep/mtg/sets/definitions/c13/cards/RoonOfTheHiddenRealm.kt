package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RoonOfTheHiddenRealm = card("Roon of the Hidden Realm") {
    manaCost = "{2}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Rhino Soldier"
    power = 4
    toughness = 4
    oracleText = "Vigilance, trample\n" +
        "{2}, {T}: Exile another target creature. Return that card to the battlefield under its owner's " +
        "control at the beginning of the next end step."

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val creature = target(TargetFilter.Creature.other())
        effect = Patterns.Exile.exileUntilEndStep(creature)
        description = "{2}, {T}: Exile another target creature. Return it under its owner's control at the next end step."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "206"
        artist = "Steve Prescott"
        flavorText = "\"Time and space are just new battlefields to be mastered.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfd7e77a-bfc0-4d8c-b6fd-a190d9ecf3cf.jpg?1783939648"
        ruling("2013-10-17", "If Roon of the Hidden Realm's ability targets a commander, that card's owner may choose to have it go to the command zone after it is exiled. If they do, it will not be returned to the battlefield at the beginning of the next end step.")
    }
}
