package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Flay = card("Flay") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card at random. Then that player discards another card at random unless " +
        "they pay {1}."

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardRandom(1, t) then Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{1}"),
            player = t,
            suffer = Patterns.Hand.discardRandom(1, t),
            consequenceDescription = "discard another card at random"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Matthew D. Wilson"
        flavorText = "The Keldons would never admit it, but Greel unsettles them, too."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6fe155f-bfb2-49d8-83f0-ab1047a961d1.jpg?1783945784"
        ruling("2004-10-04", "The player gets the option to pay when this spell resolves.")
    }
}
