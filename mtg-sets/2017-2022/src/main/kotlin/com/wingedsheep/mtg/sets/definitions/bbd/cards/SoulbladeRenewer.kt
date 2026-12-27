package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulbladeRenewer = card("Soulblade Renewer") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 2
    toughness = 2
    oracleText = "Partner with Soulblade Corrupter (When this creature enters, target player may put Soulblade Corrupter into their hand from their library, then shuffle.)\n" +
        "When this creature enters, support 2. (Put a +1/+1 counter on each of up to two other target creatures.)"

    partnerWith("Soulblade Corrupter")

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.OtherCreature, count = 2, optional = true)
        effect = Effects.ForEachTarget(
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)),
        )
        description = "When this creature enters, support 2 — put a +1/+1 counter on each of up " +
            "to two other target creatures."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Suzanne Helmigh"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/8897c406-fdec-44af-bc66-eacf245874a8.jpg?1783934873"
        ruling("2018-06-08", "You can't put more than one +1/+1 counter on any one target using the support action.")
        ruling("2018-06-08", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2018-06-08", "A nonlegendary creature can't be your commander, even if it has a \"partner with\" ability.")
        ruling("2018-06-08", "Support can target a creature another player controls.")
        ruling("2018-06-08", "If a spell with support has other abilities that target creatures, those abilities and the support ability can target the same creature.")
        ruling("2018-06-08", "If some, but not all, targets for a spell become illegal, the remaining targets are affected as appropriate. If all of a spell's targets become illegal, that spell doesn't resolve.")
    }
}
