package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ProwlingGeistcatcher = card("Prowling Geistcatcher") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 4
    oracleText = "Whenever you sacrifice another creature, exile it. If that creature was a token, put a +1/+1 " +
        "counter on this creature.\n" +
        "When this creature leaves the battlefield, return each card exiled with it to the battlefield " +
        "under your control."

    triggeredAbility {
        // Token status is checked at sacrifice. A token has ceased to exist before the trigger resolves.
        trigger = Triggers.you.sacrificesAnother(GameObjectFilter.Creature.token())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.sacrificesAnother(GameObjectFilter.Creature.nontoken())
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD, linkToSource = true)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84ed5b16-273a-432b-895b-791ffaa5148d.jpg?1783925376"
        ruling("2021-09-24", "If you sacrifice a nontoken creature you control but don't own, Prowling Geistcatcher will still cause you to exile that card from its owner's graveyard. The card will be returned to the battlefield under your control with the rest of the exiled cards when Prowling Geistcatcher's last ability resolves.")
        ruling("2021-09-24", "If you sacrifice a creature token you control but don't own, you will still put a +1/+1 counter on Prowling Geistcatcher.")
    }
}
