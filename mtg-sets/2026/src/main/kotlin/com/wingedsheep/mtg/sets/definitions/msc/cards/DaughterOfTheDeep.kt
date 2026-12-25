package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DaughterOfTheDeep = card("Daughter of the Deep") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Noble"
    power = 2
    toughness = 1
    oracleText = "Whenever you draw your second card each turn, create a 1/1 blue Merfolk creature token.\n" +
        "{U}, {T}: Target Merfolk can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Merfolk"),
            colors = setOf(Color.BLUE),
            imageUri = "https://cards.scryfall.io/normal/front/7/f/7f7a4f95-f12b-4c28-a6f7-f3c64364abba.jpg?1783902797"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Merfolk")))
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "618"
        artist = "Kevin Glint"
        flavorText = "\"Our kingdom stretches to every corner of the planet. We are her true rulers.\"\n—Princess Fen"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19e0d68e-7972-4c2a-af4d-8c77c67a8f2e.jpg?1783903076"
    }
}
