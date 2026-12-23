package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val TotalWar = card("Total War") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a player attacks with one or more creatures, destroy all untapped non-Wall creatures " +
        "that player controls that didn't attack, except for creatures the player hasn't controlled " +
        "continuously since the beginning of the turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacks()
        effect = Effects.DestroyAll(
            GameObjectFilter.Creature.controlledByTriggeringPlayer()
                .untapped().notSubtype(Subtype.WALL).controlledSinceTurnBegan()
                .withStatePredicate(StatePredicate.Not(StatePredicate.AttackedThisCombat))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "221"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/6107388b-ec1e-401e-a407-a821c908ed8d.jpg?1783947482"
        ruling("2004-10-04", "Destroys creatures as a triggered ability on the declaration of attackers.")
    }
}
