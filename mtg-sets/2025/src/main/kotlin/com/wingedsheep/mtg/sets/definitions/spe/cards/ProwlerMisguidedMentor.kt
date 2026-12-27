package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ProwlerMisguidedMentor = card("Prowler, Misguided Mentor") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Rogue Villain"
    power = 3
    toughness = 3
    oracleText = "Prowler can't be blocked by creatures with power 2 or less.\n" +
        "Whenever Prowler deals combat damage to a player, put a +1/+1 counter on another target creature you control."

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtMost(2))
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Bartek Fedyczak"
        flavorText = "\"I made my choices, Miles, good and bad. Now you need to make yours.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/6/169fbdcd-5a08-4410-b7d4-fe04ad7891cc.jpg?1783905369"
        ruling("2025-09-19", "Prowler's first ability applies only at the time blockers are declared. For example, if Prowler is blocked by a creature with 4 power, and then an effect gives that creature -3/-0, it won't stop blocking Prowler.")
    }
}
