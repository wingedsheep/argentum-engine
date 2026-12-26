package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val HonorTheFallen = card("Honor the Fallen") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile all creature cards from all graveyards. You gain 1 life for each card exiled this way."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Creature)
            val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE))
            run(Effects.GainLife(DynamicAmounts.distinctEntitiesIn(exiled)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Terese Nielsen"
        flavorText = "\"May the River claim Cho-Manno's body, wherever it lies.\"\n—Ta-Karnst, Cho-Arrim healer"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70147617-10e0-413d-be0a-a888b9cb6b97.jpg?1783945980"
    }
}
