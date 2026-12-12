package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sarcomite Myr
 * {2}{U}
 * Artifact Creature — Phyrexian Myr
 * 2/1
 *
 * {2}: This creature gains flying until end of turn.
 * {2}, Sacrifice this creature: Draw a card.
 */
val SarcomiteMyr = card("Sarcomite Myr") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Phyrexian Myr"
    power = 2
    toughness = 1
    oracleText = "{2}: This creature gains flying until end of turn.\n" +
        "{2}, Sacrifice this creature: Draw a card."

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Michael Bruinsma"
        flavorText = "\"A horrible sight, yes, but the sounds . . . Its twanging tendons and grinding gears are almost musical.\"\n—Brudiclad, Telchor engineer"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77a425d3-a0b7-4d8d-8013-a27c59758b28.jpg"
    }
}
