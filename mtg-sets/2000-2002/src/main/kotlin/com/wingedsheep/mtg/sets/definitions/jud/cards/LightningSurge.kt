package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val LightningSurge = card("Lightning Surge") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Lightning Surge deals 4 damage to any target.\n" +
        "Threshold — If there are seven or more cards in your graveyard, instead Lightning Surge deals 6 damage to that permanent or player and the damage can't be prevented.\n" +
        "Flashback {5}{R}{R} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.If(
            condition = Conditions.CardsInGraveyardAtLeast(7),
            then = Effects.DealDamage(6, recipient, cantBePrevented = true),
            otherwise = Effects.DealDamage(4, recipient),
        )
    }

    keywordAbility(KeywordAbility.flashback("{5}{R}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/0452d78d-eafc-4ccb-a478-d1f46bcefffe.jpg"
    }
}
