package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AmzuSwarmsHunger = card("Amzu, Swarm's Hunger") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Insect Shaman"
    power = 3
    toughness = 3
    oracleText = "Flying, menace\n" +
        "Other Insects you control have menace.\n" +
        "Whenever one or more cards leave your graveyard, you may create a 1/1 black and green Insect creature token, then put a number of +1/+1 counters on it equal to the greatest mana value among those cards. Do this only once each turn."

    keywords(Keyword.FLYING, Keyword.MENACE)

    staticAbility {
        ability = GrantKeyword(
            Keyword.MENACE, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Insect"), excludeSelf = true)
        )
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).leaveYourGraveyard()
        optional = true
        effectOncePerTurn = true
        effect = Effects.Pipeline {
            val greatest = filter(CollectionSlot.TriggerCaptured, CollectionFilter.GreatestManaValue)
            run(Effects.CreateToken(1, 1, setOf(Color.BLACK, Color.GREEN), setOf("Insect")))
            run(Effects.AddCountersToCollection(
                CollectionSlot.CreatedTokens, CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.manaValueOf(greatest)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/634f6f70-347e-436f-abf9-4a573472e2c8.jpg?1783912578"
        ruling("2024-02-02", "If multiple cards leave your graveyard at the same time, Amzu, Swarm's Hunger's ability will trigger only once.")
    }
}
