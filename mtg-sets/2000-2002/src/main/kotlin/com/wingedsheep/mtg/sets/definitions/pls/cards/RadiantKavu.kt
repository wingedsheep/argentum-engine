package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val RadiantKavu = card("Radiant Kavu") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Creature — Kavu"
    power = 3
    toughness = 3
    oracleText = "{R}{G}{W}: Prevent all combat damage blue creatures and black creatures would deal this turn."

    activatedAbility {
        cost = Costs.Mana("{R}{G}{W}")
        effect = Effects.PreventCombatDamageFrom(GameObjectFilter.Creature.withAnyColor(Color.BLUE, Color.BLACK))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Ron Spencer"
        flavorText = "When angered or frightened, it protects itself with a burst of blinding light."
        imageUri = "https://cards.scryfall.io/normal/front/1/5/153077a8-38c0-44aa-9b84-cdd9ade50ad6.jpg?1783945603"
    }
}
