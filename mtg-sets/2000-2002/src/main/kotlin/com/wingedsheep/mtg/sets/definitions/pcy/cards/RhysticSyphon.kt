package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RhysticSyphon = card("Rhystic Syphon") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Unless target player pays {3}, that player loses 5 life and you gain 5 life."

    spell {
        val t = target(Targets.Player)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{3}"),
            suffer = Effects.LoseLife(5, t) then Effects.GainLife(5),
            player = t,
            consequenceDescription = "lose 5 life and let Rhystic Syphon's controller gain 5 life"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Ron Spencer"
        flavorText = "Jamuraan wizards are linked together by magic, a bond that only the wicked dare exploit."
        imageUri = "https://cards.scryfall.io/normal/front/7/5/750c5df2-e299-4bf3-8018-725893702314.jpg?1783945781"
    }
}
