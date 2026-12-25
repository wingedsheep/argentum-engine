package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AlbinoTroll = card("Albino Troll") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Troll"
    power = 3
    toughness = 3
    oracleText = "Echo {1}{G} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "{1}{G}: Regenerate this creature."

    echo(ManaCost.parse("{1}{G}"))

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "231"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58a3c112-f0c1-4d30-8df6-63fc01356a4f.jpg?1783946321"
    }
}
