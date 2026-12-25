package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedByFewerThan
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhyrexianColossus = card("Phyrexian Colossus") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Golem"
    power = 8
    toughness = 8
    oracleText = "This creature doesn't untap during your untap step.\n" +
        "Pay 8 life: Untap this creature.\n" +
        "This creature can't be blocked except by three or more creatures."

    flags(AbilityFlag.DOESNT_UNTAP)

    activatedAbility {
        cost = Costs.PayLife(8)
        effect = Effects.Untap(EffectTarget.Self)
    }

    staticAbility {
        ability = CantBeBlockedByFewerThan(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "305"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b0ba37a-ce52-4c01-89aa-25e90cda04ba.jpg?1783946305"
    }
}
