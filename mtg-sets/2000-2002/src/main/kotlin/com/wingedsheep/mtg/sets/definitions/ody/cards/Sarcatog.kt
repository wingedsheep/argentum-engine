package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Sarcatog = card("Sarcatog") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Atog"
    power = 1
    toughness = 2
    oracleText = "Exile two cards from your graveyard: This creature gets +1/+1 until end of turn.\n" +
        "Sacrifice an artifact: This creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Artifact)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.ExileFromGraveyard(2)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "293"
        artist = "Mark Brill"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/760a329c-e815-49d3-8df1-d052ce19b0c6.jpg?1783945206"
    }
}
