package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoldFolk = card("Mold Folk") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Fungus Warrior"
    power = 1
    toughness = 1
    oracleText = "Lifelink\n" +
        "Mold Harvest — {1}, Sacrifice another creature or an artifact: Put a +1/+1 counter on this creature."

    keywords(Keyword.LIFELINK)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Creature.notSourceItself() or GameObjectFilter.Artifact))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133"
        artist = "Piotr Foksowicz"
        flavorText = "\"Corpses of those slain by russet mold grow new moldies. Not the legacy most of us aspire to.\"\n—Elminster"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c5da403-d791-4ad4-a949-e8a56459cac1.jpg?1783922759"
    }
}
