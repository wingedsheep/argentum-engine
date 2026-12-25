package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.references.Player

val PathOfTheSchemer = card("Path of the Schemer") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player mills two cards. Then you put a creature card from a graveyard onto the battlefield " +
        "under your control. It's an artifact in addition to its other types.\n" +
        "Will of the Planeswalkers — Starting with you, each player votes for planeswalk or chaos. If " +
        "planeswalk gets more votes, planeswalk. If chaos gets more votes or the vote is tied, chaos ensues."

    spell {
        effect = Effects.Pipeline {
            forEachPlayer(Player.Each) { mill(2) }
            val creatures = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Creature)
            val card = chooseExactly(1, creatures, prompt = "Choose a creature card to return")
            move(
                card, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You),
                entersWith = EntersWithCharacteristics(addedCardTypes = setOf(CardType.ARTIFACT))
            )
        } then
            // The vote happens even without a planar deck.
            Effects.Vote(listOf("Planeswalk", "Chaos"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Josu Hernaiz"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5832df72-99dc-4c9e-b8e6-90b666abf08d.jpg?1783917285"
        ruling("2023-04-14", "The creature card you put onto the battlefield may be one that was just milled, or it may be one that was already in a graveyard.")
    }
}
