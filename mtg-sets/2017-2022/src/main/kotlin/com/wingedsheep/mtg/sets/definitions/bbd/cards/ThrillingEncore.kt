package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player

val ThrillingEncore = card("Thrilling Encore") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Put onto the battlefield under your control all creature cards in all graveyards that were put " +
        "there from the battlefield this turn."

    spell {
        effect = Effects.Pipeline {
            val fallen = gather(
                Zone.GRAVEYARD, Player.Each,
                GameObjectFilter.Creature.withStatePredicate(StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn)
            )
            move(fallen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Alex Konstad"
        flavorText = "\"Welcome to the winning team.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20b4d2f6-c49c-45d7-b172-2628d336e843.jpg?1783934860"
        ruling("2018-06-08", "Cards that aren't creature cards won't be returned to the battlefield, even if an effect made those cards creatures when they were last on the battlefield.")
        ruling("2018-06-08", "Creature spells that were countered never entered the battlefield, so Thrilling Encore won't return them to the battlefield.")
        ruling("2018-06-08", "In a multiplayer game, if a player leaves the game, all cards that player owns leave as well. If you leave the game, all creatures put onto the battlefield with Thrilling Encore that you controlled but didn't own are exiled.")
    }
}
