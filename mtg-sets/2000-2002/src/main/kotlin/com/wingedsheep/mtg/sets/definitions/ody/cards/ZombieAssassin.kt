package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ZombieAssassin = card("Zombie Assassin") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Assassin"
    power = 3
    toughness = 2
    oracleText = "{T}, Exile two cards from your graveyard and this creature: Destroy target nonblack creature. It " +
        "can't be regenerated."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.ExileFromGraveyard(2), Costs.ExileSelf)
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(t, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "168"
        artist = "Pete Venters"
        flavorText = "\"Zombies don't kill. They recruit.\"\n—Braids, dementia summoner"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4649311-1300-42fb-ac10-90490756c7aa.jpg?1783945237"
    }
}
