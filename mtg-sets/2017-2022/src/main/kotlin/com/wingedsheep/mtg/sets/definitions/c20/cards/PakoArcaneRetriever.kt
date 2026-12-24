package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PakoArcaneRetriever = card("Pako, Arcane Retriever") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Elemental Dog"
    power = 3
    toughness = 3
    oracleText = "Partner with Haldan, Avid Arcanist\n" +
        "Haste\n" +
        "Whenever Pako attacks, exile the top card of each player's library and put a fetch counter on " +
        "each of them. Put a +1/+1 counter on Pako for each noncreature card exiled this way."

    keywordAbility(KeywordAbility.partnerWith("Haldan, Avid Arcanist"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            player.asPlayer,
            Effects.May(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Any.named("Haldan, Avid Arcanist"),
                    count = 1,
                    destination = SearchDestination.HAND,
                    reveal = true,
                    shuffleAfter = true,
                )
            ),
        )
    }

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.Each))
            val exiled = moveTracked(top, CardDestination.ToZone(Zone.EXILE), addCounterType = CounterType.FETCH)
            val noncreatures = filter(exiled, GameObjectFilter.Noncreature)
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, noncreatures.count, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "13"
        artist = "Manuel Castañón"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/066c8f63-52e6-475e-8d27-6ee37e92fc05.jpg?1783931230"
        ruling("2020-04-17", "You exile cards and put +1/+1 counters on Pako all while Pako's last ability is resolving. Nothing can happen between the two, and no player may choose to take actions.")
    }
}
