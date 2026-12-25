package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnceOnlyAbilityKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MarvelBoyNohVarr = card("Marvel Boy, Noh-Varr") {
    manaCost = "{1}{R/W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Kree Soldier Hero"
    power = 1
    toughness = 1
    oracleText = "Whenever another creature you control enters and whenever you activate a power-up ability, put a " +
        "+1/+1 counter on Marvel Boy."

    triggeredAbility {
        trigger = Triggers.or(Triggers.another(GameObjectFilter.Creature.youControl()).enters(), Triggers.you.activatesAbility(onceOnlyKind = OnceOnlyAbilityKind.POWER_UP))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "743"
        artist = "Immanuela Crovius"
        flavorText = "\"I come from a dimension of universal enlightenment and transcendental peace. Do you have any idea how boring that is?\""
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89abf5d4-d462-4f6c-aa47-3df67a5e1a6f.jpg?1783903031"
    }
}
