package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Magus of the Scroll
 * {R}
 * Creature — Human Wizard
 * 1/1
 * {3}, {T}: Choose a card name, then reveal a card at random from your hand. If that card has the
 * chosen name, this creature deals 2 damage to any target.
 */
val MagusOfTheScroll = card("Magus of the Scroll") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{3}, {T}: Choose a card name, then reveal a card at random from your hand. If that card has " +
        "the chosen name, this creature deals 2 damage to any target."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val victim = target(Targets.Any)
        effect = Effects.Pipeline {
            val chosenName = chooseCardName()
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val revealed = chooseRandom(1, from = hand)
            reveal(revealed)
            ifNotEmpty(revealed, filter = GameObjectFilter.Any.namedFromVariable(chosenName)) {
                run(Effects.DealDamage(2, victim))
            }
        }
        description = "{3}, {T}: Choose a card name, then reveal a card at random from your hand. If that card " +
            "has the chosen name, this creature deals 2 damage to any target."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "169"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/6060cada-52bf-4ef2-8a26-8ba04dded458.jpg?1783943219"
    }
}
