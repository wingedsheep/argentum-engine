package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val BanonTheReturnersLeader = card("Banon, the Returners' Leader") {
    manaCost = "{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Cleric Rebel"
    power = 1
    toughness = 3
    oracleText = "Pray — Once during each of your turns, you may cast a creature spell from among cards in your " +
        "graveyard that were put there from anywhere other than the battlefield this turn.\n" +
        "Whenever you attack, you may pay {1} and discard a card. If you do, draw a card."

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Creature.putIntoGraveyardThisTurn()
                .withStatePredicate(StatePredicate.Not(StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn)),
            duringYourTurnOnly = true, oncePerTurn = true
        )
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.MayPay(ManaCost.parse("{1}"), Effects.IfYouDo(Effects.Discard(1), Effects.DrawCards(1)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Daniel Landerman"
        flavorText = "\"You are this world's last ray of light... our final hope.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63e84ece-b129-457d-84ed-b4280120f08b.jpg?1783906347"
        ruling("2025-06-06", "You pay all costs and follow all timing rules for cards played with the permission granted by Banon's first ability.")
    }
}
