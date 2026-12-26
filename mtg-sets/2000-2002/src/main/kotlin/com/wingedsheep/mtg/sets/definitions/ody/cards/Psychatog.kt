package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Psychatog = card("Psychatog") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Atog"
    power = 1
    toughness = 2
    oracleText = "Discard a card: This creature gets +1/+1 until end of turn.\n" +
        "Exile two cards from your graveyard: This creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Discard()
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.ExileFromGraveyard(2)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "292"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/6757bf0e-489f-4be2-9e41-463b59f00dd1.jpg?1783945205"
    }
}
