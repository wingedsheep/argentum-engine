package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NezumiShadowWatcher = card("Nezumi Shadow-Watcher") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat Warrior"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Destroy target Ninja."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Ninja")))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Pete Venters"
        flavorText = "\"The Okiba Gang! Night-cursed thieves and assassins! I've had enough of their meddling! Triple the guard!\"\n—Marrow-Gnawer"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04bdcdce-68fb-460b-874d-40df7afd99ca.jpg?1783944197"
    }
}
