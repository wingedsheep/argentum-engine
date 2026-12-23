package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoldeviSteamBeast = card("Soldevi Steam Beast") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Beast"
    power = 4
    toughness = 2
    oracleText = "Whenever this creature becomes tapped, target opponent gains 2 life.\n" +
        "{2}: Regenerate this creature."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        val opponent = target(Targets.Opponent)
        effect = Effects.GainLife(2, opponent)
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133a"
        artist = "Bill Sienkiewicz"
        flavorText = "\"Dagsson saw the steam as life-giving—until his followers felt its scalding touch.\"\n—Sorine Relicbane, Soldevi Heretic"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ead79d2c-170e-4106-962d-d69c4b5fead0.jpg?1783947158"
    }
}
