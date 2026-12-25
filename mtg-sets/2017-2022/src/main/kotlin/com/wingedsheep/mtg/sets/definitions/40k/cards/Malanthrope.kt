package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Malanthrope = card("Malanthrope") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Tyranid"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Scavenge the Dead — When this creature enters, exile target player's graveyard. Put a +1/+1 " +
        "counter on this creature for each creature card exiled this way."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, t.asPlayer, GameObjectFilter.Any))
            exile(cards, t.asPlayer)
            val matching = filter(cards, GameObjectFilter.Creature)
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, matching.count, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Ørjan Ruttenborg Svendsen"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28d4eb51-a6ec-488a-a79a-ec4676d7af52.jpg?1783920843"
    }
}
