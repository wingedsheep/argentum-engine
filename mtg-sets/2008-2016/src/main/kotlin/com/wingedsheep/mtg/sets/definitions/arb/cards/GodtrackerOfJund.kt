package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Godtracker of Jund
 * {1}{R}{G}
 * Creature — Elf Shaman
 * 2/2
 * Whenever a creature you control with power 5 or greater enters, you may put a +1/+1 counter on
 * this creature.
 */
val GodtrackerOfJund = card("Godtracker of Jund") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "GR"
    typeLine = "Creature — Elf Shaman"
    power = 2
    toughness = 2
    oracleText = "Whenever a creature you control with power 5 or greater enters, you may put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.powerAtLeast(5).youControl()).enters()
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Justin Sweet"
        flavorText = "\"The behemoths are content to graze like cattle, while dragons rage and conquer. I know which example I'll follow.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bd3fb7a-3eed-4b0a-9de0-ed8b7cf03533.jpg"
    }
}
