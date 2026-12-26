package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhyrexianProwler = card("Phyrexian Prowler") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Zombie Mercenary"
    power = 3
    toughness = 3
    oracleText = "Fading 3 (This creature enters with three fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "Remove a fade counter from this creature: This creature gets +1/+1 until end of turn."

    keywordAbility(KeywordAbility.fading(3))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.FADE)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "65"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e26f79b5-780a-4cbb-b49d-01673a411d1f.jpg?1783945826"
    }
}
