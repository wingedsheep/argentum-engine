package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val KrovikanSorcerer = card("Krovikan Sorcerer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard Sorcerer"
    power = 1
    toughness = 1
    oracleText = "{T}, Discard a nonblack card: Draw a card.\n" +
        "{T}, Discard a black card: Draw two cards, then discard one of them."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Discard(GameObjectFilter.Any.notColor(Color.BLACK)))
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Discard(GameObjectFilter.Any.withColor(Color.BLACK)))
        effect = Effects.Pipeline {
            val before = gather(Zone.HAND)
            run(Effects.DrawCards(2))
            val after = gather(Zone.HAND, filter = GameObjectFilter.Any.drawnThisTurn())
            val drawn = exclude(after, minus = before)
            ifNotEmpty(drawn) {
                discard(chooseExactly(1, drawn, prompt = "Choose one of the cards just drawn to discard"))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "81"
        artist = "Pat Lewis"
        flavorText = "\"These Sorcerers always seem to have another surprise up their sleeves.\"\n—Zur the Enchanter"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c5fc053-7b0b-4e76-bf87-ccdb1e8752ed.jpg?1783947513"
    }
}
