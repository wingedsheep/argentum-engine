package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player

val EchoingReturn = card("Echoing Return") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return target creature card and all other cards with the same name as that card from your graveyard to your hand."

    spell {
        val x = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Pipeline {
            val matched = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Any.sharingNameWith(x) or
                GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(x)))
            toHand(matched)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Matt Stewart"
        flavorText = "A single ambition unleashes a legion of horrors."
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39eb0e67-f989-4430-b2d6-b8b647f0b7ca.jpg?1783926862"
        ruling("2021-06-18", "If the target is illegal as Echoing Return tries to resolve (most likely because it is no longer in your graveyard), it will be removed from the stack and do nothing, even if there are cards with the same name in your graveyard.")
    }
}
