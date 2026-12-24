package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TashaTheWitchQueen = card("Tasha, the Witch Queen") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Planeswalker — Tasha"
    oracleText = "Whenever you cast a spell you don't own, create a 3/3 black Demon creature token.\n" +
        "+1: Draw a card. For each opponent, exile up to one target instant or sorcery card from that " +
        "player's graveyard and put a page counter on it.\n" +
        "−3: You may cast a spell from among cards in exile with page counters on them without paying its " +
        "mana cost.\n" +
        "Tasha, the Witch Queen can be your commander."

    startingLoyalty = 4

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.youDontOwn())
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Demon"),
            colors = setOf(Color.BLACK),
            imageUri = "https://cards.scryfall.io/normal/front/d/7/d744d755-ac09-4511-8664-5ff973e92fc5.jpg?1783922321"
        )
    }

    loyaltyAbility(1) {
        target = TargetObject(filter = TargetFilter((GameObjectFilter.Instant or GameObjectFilter.Sorcery).ownedByOpponent(), zone = Zone.GRAVEYARD), unlimited = true, ownerDistribution = OwnerDistribution.UP_TO_ONE)
        effect = Effects.DrawCards(1) then Effects.ForEachTarget(Effects.Exile(EffectTarget.ContextTarget(0), fromZone = Zone.GRAVEYARD, addCounterType = CounterType.PAGE))
    }

    loyaltyAbility(-3) {
        effect = Effects.Pipeline {
            val pages = gather(Zone.EXILE, Player.Each, GameObjectFilter.Nonland.withCounter(CounterType.PAGE))
            castOneForFree(pages)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "294"
        artist = "Martina Fačková"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1c5f679-82d0-4434-9f13-d39ad57282b8.jpg?1783922685"
        ruling("2022-06-10", "You may cast a spell from among the exiled cards only as Tasha's last loyalty ability resolves. You may not wait and cast a spell from among them at a later time.")
    }
}
