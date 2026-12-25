package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MyojinOfCrypticDreams = card("Myojin of Cryptic Dreams") {
    manaCost = "{5}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Myojin of Cryptic Dreams enters with an indestructible counter on it if you cast it from your hand.\n" +
        "Remove an indestructible counter from Myojin of Cryptic Dreams: Copy target permanent spell you " +
        "control three times. (The copies become tokens.)"

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.INDESTRUCTIBLE,
            count = 1,
            selfOnly = true,
            condition = Conditions.YouCastIt(Zone.HAND)
        )
    )

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.INDESTRUCTIBLE)
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl(), zone = Zone.STACK))
        effect = Effects.CopyTargetSpell(t, copies = DynamicAmounts.fixed(3), mayChooseNewTargets = false)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Yigit Koroglu"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31142a36-3676-4ce4-9f5b-d9252fc30739.jpg?1783923986"
        ruling("2022-02-18", "If you copy a permanent spell that has targets, such as an Aura spell, those targets remain unchanged.")
    }
}
