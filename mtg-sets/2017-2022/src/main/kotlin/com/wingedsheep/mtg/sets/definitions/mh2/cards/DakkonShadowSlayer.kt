package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val DakkonShadowSlayer = card("Dakkon, Shadow Slayer") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "BUW"
    typeLine = "Legendary Planeswalker — Dakkon"
    oracleText = "Dakkon enters with a number of loyalty counters on him equal to the number of lands you control.\n" +
        "+1: Surveil 2.\n" +
        "−3: Exile target creature.\n" +
        "−6: You may put an artifact card from your hand or graveyard onto the battlefield."

    startingLoyalty = 0
    replacementEffect(EntersWithDynamicCounters(CounterType.LOYALTY, DynamicAmounts.landsYouControl()))

    loyaltyAbility(+1) {
        effect = Effects.Surveil(2)
        description = "Surveil 2."
    }

    loyaltyAbility(-3) {
        val t = target(TargetFilter.Creature)
        effect = Effects.Exile(t)
        description = "Exile target creature."
    }

    loyaltyAbility(-6) {
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), Player.You, GameObjectFilter.Artifact))
            val chosen = chooseUpTo(1, from = cards, prompt = "You may put an artifact onto the battlefield")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
        description = "You may put an artifact card from your hand or graveyard onto the battlefield."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "192"
        artist = "Richard Kane Ferguson"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0013a9c4-77a1-418d-85c2-bd68b65cd3d4.jpg?1783926818"
        ruling("2024-01-12", "When you surveil, you may put all the cards you look at back on top of your library, you may put all of those cards into your graveyard, or you may put some of those cards on top and the rest of them into your graveyard.")
    }
}
