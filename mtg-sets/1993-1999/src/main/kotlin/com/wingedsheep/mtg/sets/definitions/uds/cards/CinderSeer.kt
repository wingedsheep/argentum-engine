package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CinderSeer = card("Cinder Seer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}{R}, {T}: Reveal any number of red cards in your hand. This creature deals X damage to any " +
        "target, where X is the number of cards revealed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.RED))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of red cards from your hand"
            )
            reveal(revealed)
            run(Effects.DealDamage(revealed.count, t))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "78"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d96e7522-e0bc-4e23-8e4b-40a0c28ea986.jpg?1783946069"
        ruling("2004-10-04", "You can reveal zero cards and deal zero damage.")
    }
}
