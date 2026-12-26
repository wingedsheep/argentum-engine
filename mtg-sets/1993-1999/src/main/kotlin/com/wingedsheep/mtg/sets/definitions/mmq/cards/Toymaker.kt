package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Toymaker = card("Toymaker") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{1}, {T}, Discard a card: Target noncreature artifact becomes an artifact creature with power and " +
        "toughness each equal to its mana value until end of turn. (It retains its abilities.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.DiscardCard)
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.BecomeCreatureWithManaValueStats(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "314"
        artist = "Frank Kelly Freas"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76f3992a-553c-4032-b144-55aad2f909f1.jpg?1783945909"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
