package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quillspike
 * {2}{B/G}
 * Creature — Beast
 * 1/1
 * {B/G}, Remove a -1/-1 counter from a creature you control: This creature gets +3/+3 until
 * end of turn.
 */
val Quillspike = card("Quillspike") {
    manaCost = "{2}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Beast"
    power = 1
    toughness = 1
    oracleText = "{B/G}, Remove a -1/-1 counter from a creature you control: " +
        "This creature gets +3/+3 until end of turn."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{B/G}"),
            Costs.RemoveCounters(1, CounterType.MINUS_ONE_MINUS_ONE, Filters.Creature),
        )
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14cb4054-d5d6-4015-ae86-6f99280afe0a.jpg?1783942668"
    }
}
