package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HulkBrutalBrawler = card("Hulk, Brutal Brawler") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Gamma Berserker Hero"
    power = 4
    toughness = 4
    oracleText = "Hulk attacks each combat if able.\n" +
        "Whenever Hulk attacks, put a +1/+1 counter on each other creature you control."

    staticAbility {
        ability = MustAttack(GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(GroupFilter.OtherCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "833"
        artist = "Myles Wohl"
        flavorText = "\"Puny Banner thinks he can keep me locked away! I want to be free!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46d9f159-715e-4450-9f83-0fd050e2382e.jpg?1783902999"
    }
}
