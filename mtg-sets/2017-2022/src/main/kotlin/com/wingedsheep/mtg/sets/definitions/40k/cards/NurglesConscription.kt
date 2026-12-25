package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val NurglesConscription = card("Nurgle's Conscription") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Put target creature card from an opponent's graveyard onto the battlefield tapped under your " +
        "control, then exile that player's graveyard."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.PutOntoBattlefieldFromGraveyard(t, underYourControl = true, tapped = true) then
            Effects.Pipeline {
            val owner = Player.OwnerOf("that player", t)
            exile(gather(CardSource.FromZone(Zone.GRAVEYARD, owner, GameObjectFilter.Any)), owner)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44★"
        artist = "Ørjan Ruttenborg Svendsen"
        flavorText = "\"In the embrace of the great Nurgle, I am no longer afraid, for with His pestilential favour I have become that which I once most feared: Death.\"\n—Kulvain Hestarius of the Death Guard"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/076213d7-49d9-40a8-93d5-bf1429a8862a.jpg?1783920918"
    }
}
