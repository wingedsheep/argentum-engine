package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheEverChangingDane = card("The Ever-Changing 'Dane") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Shapeshifter"
    power = 3
    toughness = 3
    oracleText = "{1}, Sacrifice another creature: The Ever-Changing 'Dane becomes a copy of the sacrificed " +
        "creature, except it has this ability."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeAnother(GameObjectFilter.Creature))
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = EffectTarget.SacrificedAsCost(),
            affected = EffectTarget.Self,
            retainActivatingAbility = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Campbell White"
        flavorText = "He could be anyone, anywhere, but he'll never again be \"half\" of anything."
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a17c5b28-e7d1-4ca6-bf6b-0a4c8b757232.jpg?1783921466"
        ruling("2022-09-09", "If The Ever-Changing ’Dane becomes a copy of a token creature, it copies the original characteristics of that token as defined by the effect that put it onto the battlefield. It won’t become a token creature.")
        ruling("2022-09-09", "The Ever-Changing ’Dane copies the printed values of the creature plus any copy effects that have been applied to it. It won’t copy any other effects that have changed that creature’s power, toughness, color, and so on. The Ever-Changing ’Dane won’t copy any counters on the creature, but The Ever-Changing ’Dane will retain any counters it already had on it.")
        ruling("2022-09-09", "If another creature becomes a copy of The Ever-Changing ’Dane, it will become a copy of whatever The Ever-Changing ’Dane is currently copying (if anything), plus it will have the activated ability.")
        ruling("2022-09-09", "The copy effect lasts indefinitely. Often, it will last until it is overwritten by another copy effect (if it copies another creature on a future turn, perhaps).")
        ruling("2022-09-09", "When The Ever-Changing ’Dane becomes a copy of a creature, it’s neither entering nor leaving the battlefield. Any enters-the-battlefield or leaves-the-battlefield abilities won’t trigger.")
    }
}
