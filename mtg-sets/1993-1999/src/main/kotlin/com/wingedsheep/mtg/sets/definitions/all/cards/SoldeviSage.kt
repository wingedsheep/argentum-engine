package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SoldeviSage = card("Soldevi Sage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}, Sacrifice two lands: Draw three cards, then discard one of them."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeMultiple(2, GameObjectFilter.Land))
        effect = Effects.Pipeline {
            val before = gather(Zone.HAND)
            run(Effects.DrawCards(3))
            val drawn = exclude(gather(Zone.HAND), before)
            discard(chooseExactly(1, drawn, prompt = "Discard one of the cards just drawn"))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "34a"
        artist = "Carol Heyer"
        flavorText = "\"To hide the truth is more than folly—it is fatal.\"\n—Sorine Relicbane, Soldevi Heretic"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07392841-2df5-47f1-9868-edae3376e35a.jpg?1783947192"
    }
}
