package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PusKami = card("Pus Kami") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "{B}, Sacrifice this creature: Destroy target nonblack creature.\n" +
        "Soulshift 6 (When this creature dies, you may return target Spirit card with mana value 6 or less from your graveyard to your hand.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(t)
    }

    soulshift(6)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f142dea-4751-453f-93a5-c8fdaba8a1b3.jpg?1783944196"
    }
}
