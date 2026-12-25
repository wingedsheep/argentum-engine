package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LegionVanguard = card("Legion Vanguard") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Soldier"
    power = 2
    toughness = 2
    oracleText = "{1}, Sacrifice another creature: This creature explores. (Reveal the top card of your library. " +
        "Put that card into your hand if it's a land. Otherwise, put a +1/+1 counter on this creature, " +
        "then put the card back or put it into your graveyard.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeAnother(GameObjectFilter.Creature))
        effect = Effects.Explore(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "John Stanko"
        flavorText = "It takes guts to be a trailblazer."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0ac1b48-dcfd-48a1-b999-ccc642596d28.jpg?1783926859"
    }
}
