package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShabrazTheSkyshark = card("Shabraz, the Skyshark") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Shark Bird"
    power = 3
    toughness = 3
    oracleText = "Partner with Brallin, Skyshark Rider\n" +
        "Flying\n" +
        "Whenever you draw a card, put a +1/+1 counter on Shabraz and you gain 1 life.\n" +
        "{W/U}: Target Human gains flying until end of turn."

    keywordAbility(KeywordAbility.partnerWith("Brallin, Skyshark Rider"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            player.asPlayer,
            Effects.May(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Any.named("Brallin, Skyshark Rider"),
                    count = 1,
                    destination = SearchDestination.HAND,
                    reveal = true,
                    shuffleAfter = true,
                )
            ),
        )
    }

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.draws()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.GainLife(1)
    }

    activatedAbility {
        cost = Costs.Mana("{W/U}")
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Human")))
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "14"
        artist = "Paul Scott Canavan"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9955d172-0b24-4c61-9dee-c935a1f26da2.jpg?1783931229"
        ruling("2020-04-17", "Shabraz's middle ability has you gain 1 life even if you can't put a +1/+1 counter on Shabraz, most likely because Shabraz has left the battlefield.")
        ruling("2020-04-17", "If a spell or ability causes you to put cards into your hand without specifically using the word \"draw,\" it's not a card drawn.")
    }
}
