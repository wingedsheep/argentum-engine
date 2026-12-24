package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MisterImmortal = card("Mister Immortal") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 2
    toughness = 1
    oracleText = "{2}{G}: Return this card from your graveyard or from exile to the battlefield tapped."

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, placement = ZonePlacement.Tapped, fromZone = Zone.GRAVEYARD)
        activateFromZone = Zone.GRAVEYARD
    }

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, placement = ZonePlacement.Tapped, fromZone = Zone.EXILE)
        activateFromZone = Zone.EXILE
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "727"
        artist = "Lucio Parrillo"
        flavorText = "Craig Hollis couldn't stay dead even if he wanted to."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca30b59b-e475-422e-8332-44144db78177.jpg?1783903036"
    }
}
