package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val X23DeadlyWeapon = card("X-23, Deadly Weapon") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Berserker Hero"
    power = 3
    toughness = 3
    oracleText = "Whenever another Mutant you control enters, put a +1/+1 counter on that creature and a +1/+1 " +
        "counter on X-23."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().withSubtype("Mutant")).enters()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "738"
        artist = "Tran Nguyen"
        flavorText = "Born in a lab. Raised to be a weapon. Determined to be so much more."
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3dc25593-46cc-4f66-8950-4e18b92d24f2.jpg?1783903034"
    }
}
