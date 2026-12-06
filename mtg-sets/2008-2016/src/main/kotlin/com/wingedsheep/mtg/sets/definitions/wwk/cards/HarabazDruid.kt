package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Harabaz Druid
 * {1}{G}
 * Creature — Human Druid Ally
 * 0/1
 * {T}: Add X mana of any one color, where X is the number of Allies you control.
 *
 * Canonical printing lives in Worldwake (the earliest real printing). "Any one color" is a single
 * color choice for all X mana ([Effects.AddAnyColorMana] over a dynamic amount, Astral Cornucopia's
 * shape); the Ally count includes the Druid itself and is read when the ability resolves.
 */
val HarabazDruid = card("Harabaz Druid") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid Ally"
    power = 0
    toughness = 1
    oracleText = "{T}: Add X mana of any one color, where X is the number of Allies you control."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Ally")).count()
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Wayne Reynolds"
        flavorText = "\"I care nothing for treasure. The land beckons me, and I cannot rest until my " +
            "feet have touched every inch of it.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78a538cf-2291-49aa-8429-17d97d454479.jpg"
    }
}
