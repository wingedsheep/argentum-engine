package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AvengersQuinjet = card("Avengers Quinjet") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this Vehicle enters or attacks, choose one —\n" +
        "• You may put a Hero creature card from your hand onto the battlefield.\n" +
        "• Return target Hero creature card from your graveyard to your hand.\n" +
        "Crew 3"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = ModalEffect.chooseOne(
            mode("You may put a Hero creature card from your hand onto the battlefield") {
                effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Creature.withSubtype("Hero"), count = 1)
            },
            mode("Return target Hero creature card from your graveyard to your hand") {
                val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou().withSubtype("Hero"), zone = Zone.GRAVEYARD))
                effect = Effects.ReturnToHandFromGraveyard(t)
            }
        )
    }

    keywordAbility(KeywordAbility.crew(3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Maxim Ruabtsev"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c090d4b3-b108-4596-9d6d-738eb5e2249c.jpg?1783903263"
    }
}
