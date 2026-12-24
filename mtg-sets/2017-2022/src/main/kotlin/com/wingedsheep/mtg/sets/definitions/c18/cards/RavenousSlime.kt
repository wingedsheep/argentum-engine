package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChangeWith
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RavenousSlime = card("Ravenous Slime") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ooze"
    power = 1
    toughness = 1
    oracleText = "This creature can't be blocked by creatures with power 2 or less.\n" +
        "If a creature an opponent controls would die, instead exile it and put a number of +1/+1 counters " +
        "equal to that creature's power on this creature."

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtMost(2))
    }

    replacementEffect(
        RedirectZoneChangeWith(
            newDestination = Zone.EXILE,
            additionalEffect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggeringPower(), EffectTarget.Self),
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.opponentControls(),
                from = Zone.BATTLEFIELD,
                to = Zone.GRAVEYARD,
            ),
        ),
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Filip Burburan"
        flavorText = "Death eventually wiggles toward us all."
        imageUri = "https://cards.scryfall.io/normal/front/5/2/528d8f5e-2d58-4526-875b-21d199267210.jpg?1783934331"
        ruling("2018-07-13", "If more than one replacement effect tries to change where a dying creature ends up, that creature's controller chooses which effect applies. For example, if two players control a Ravenous Slime, a creature controlled by a third player will be exiled by the Ravenous Slime of that third player's choice, and the other Ravenous Slime won't get +1/+1 counters.")
        ruling("2018-07-13", "The exiled creature's last known existence on the battlefield is checked to determine its power.")
        ruling("2018-07-13", "A token creature can die just like a nontoken creature before ceasing to exist. Ravenous Slime can replace this by exiling the token.")
        ruling("2018-07-13", "If an opponent's commander would die, that player may choose to put it into the command zone from exile after Ravenous Slime's replacement effect has been applied and it has received the +1/+1 counters.")
        ruling("2018-07-13", "Once a creature with power 3 or greater has blocked this creature, changing the power of the blocking creature won't cause this creature to become unblocked.")
        ruling("2018-07-13", "If Ravenous Slime dies at the same time as an opponent's creatures, the opponent's creatures are exiled.")
    }
}
