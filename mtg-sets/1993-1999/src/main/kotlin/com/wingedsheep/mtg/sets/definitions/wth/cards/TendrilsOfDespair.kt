package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TendrilsOfDespair = card("Tendrils of Despair") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Target opponent discards two cards."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))
    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Discard(2, opponent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "John Coulthart"
        flavorText = "\"Because I am incapable of tears does not mean I have no need to shed them.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5d73ddb-bd3c-4625-9f75-ba2079553915.jpg?1783946730"
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
        ruling("2004-10-04", "If the player has fewer than 2 cards, they discard whatever they have.")
    }
}
