package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider

val LapisOrbOfDragonkind = card("Lapis Orb of Dragonkind") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "{T}: Add {U}. When you spend this mana to cast a Dragon creature spell, scry 2. (Look at the top " +
        "two cards of your library, then put any number of them on the bottom and the rest on top in any " +
        "order.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE, riders = setOf(
            ManaSpellRider.TriggersWhenSpent(GameObjectFilter.Creature.withSubtype("Dragon"), Effects.Scry(2))
        ))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "82"
        artist = "Olena Richards"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26ed684b-e3a1-421d-8cfd-c5eee673a3a1.jpg?1783922783"
        ruling("2022-06-10", "If more than one {U} produced by a Lapis Orb of Dragonkind is spent to cast a single Dragon creature spell, the delayed triggered ability associated with each mana spent will trigger. You will scry 2 that many times.")
        ruling("2022-06-10", "The mana created by Lapis Orb of Dragonkind can be spent on anything, not just Dragon creature spells.")
        ruling("2022-06-10", "The delayed triggered ability will trigger whether Lapis Orb of Dragonkind is still on the battlefield or not.")
    }
}
