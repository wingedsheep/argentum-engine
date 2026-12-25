package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ConstableOfTheRealm = card("Constable of the Realm") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant Soldier"
    power = 3
    toughness = 3
    oracleText = "Renown 2 (When this creature deals combat damage to a player, if it isn't renowned, put two +1/+1 " +
        "counters on it and it becomes renowned.)\n" +
        "Whenever one or more +1/+1 counters are put on this creature, exile up to one other target " +
        "nonland permanent until this creature leaves the battlefield."

    keywordAbility(KeywordAbility.renown(2))

    triggeredAbility {
        trigger = Triggers.self.getsCounters(CounterType.PLUS_ONE_PLUS_ONE)
        val t = target(TargetFilter.NonlandPermanent.other(), optional = true)
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73b5a0a5-5486-409a-b324-668ae03fc62a.jpg?1783926894"
        ruling("2021-06-18", "If a token creature is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2021-06-18", "Renown won't trigger when a creature deals combat damage to a planeswalker or another creature. It also won't trigger when a creature deals noncombat damage to a player.")
        ruling("2021-06-18", "If Constable of the Realm leaves the battlefield before its last triggered ability resolves, the target permanent won't be exiled.")
        ruling("2021-06-18", "Constable of the Realm's last ability triggers whenever a +1/+1 counter is put on it for any reason, not just because of its renown ability.")
        ruling("2021-06-18", "Auras attached to the exiled permanent will be put into their owners' graveyards. Equipment attached to it will become unattached and remain on the battlefield. Any counters on the exiled permanent will cease to exist.")
        ruling("2021-06-18", "If a creature with renown deals combat damage to its controller because that damage was redirected, renown will trigger.")
        ruling("2021-06-18", "All permanents exiled by Constable of the Realm will return to the battlefield at the same time, and each one will enter under its owner's control.")
    }
}
