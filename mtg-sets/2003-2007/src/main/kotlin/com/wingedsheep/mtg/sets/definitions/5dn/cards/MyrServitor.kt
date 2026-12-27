package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val MyrServitor = card("Myr Servitor") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, if this creature is on the battlefield, each player returns all " +
        "cards named Myr Servitor from their graveyard to the battlefield."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD)
        effect = Effects.Pipeline {
            val servitors = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Any.named("Myr Servitor"))
            move(servitors, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "John Matson"
        flavorText = "The Krark Clan enjoys pulling them apart just to watch them reassemble one another."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06127e05-d1d6-4dd5-90e1-a93e3a51b1b0.jpg?1783944377"
        ruling("2018-12-07", "The Myr Servitor that's the source of the triggered ability must still be on the battlefield when the ability resolves. If it is, all other Myr Servitor cards are returned from all graveyards to the battlefield under their owner's control. If it's not, no Myr Servitors are returned to the battlefield.")
    }
}
