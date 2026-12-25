package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Plaguebearer = card("Plaguebearer") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 1
    toughness = 1
    oracleText = "{X}{X}{B}: Destroy target nonblack creature with mana value X."

    activatedAbility {
        cost = Costs.Mana("{X}{X}{B}")
        val t = target(TargetFilter.Creature.notColor(Color.BLACK).manaValueEqualsX())
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Ron Spencer"
        flavorText = "Its respiration is your expiration."
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8493df6-9954-4e33-867c-ca4bcf3953b2.jpg?1783946515"
    }
}
