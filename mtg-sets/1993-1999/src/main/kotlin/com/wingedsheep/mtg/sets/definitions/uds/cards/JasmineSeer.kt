package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val JasmineSeer = card("Jasmine Seer") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}{W}, {T}: Reveal any number of white cards in your hand. You gain 2 life for each card " +
        "revealed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}"), Costs.Tap)
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.WHITE))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of white cards from your hand"
            )
            reveal(revealed)
            run(Effects.GainLife(revealed.count * 2))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6641dd2-5b9c-4089-8a71-a3a1a9c29f8b.jpg?1783946085"
        ruling("2004-10-04", "You can reveal zero cards and gain zero life.")
    }
}
