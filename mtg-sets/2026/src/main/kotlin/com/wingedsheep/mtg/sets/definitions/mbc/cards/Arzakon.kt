package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val Arzakon = card("Arzakon") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Planeswalker — Arzakon"
    oracleText = "+2: Arzakon deals 3 damage to any other target.\n" +
        "−3: Create a Black Lotus token. (It's a {0} artifact with \"{T}, Sacrifice this token: Add three " +
        "mana of any one color.\")\n" +
        "−7: Each player shuffles their hand and graveyard into their library, then draws seven cards.\n" +
        "Arzakon can be your commander."

    startingLoyalty = 4

    loyaltyAbility(2) {
        val t = target(AnyTarget(filter = GameObjectFilter.Any.notSourceItself()))
        effect = Effects.DealDamage(3, t)
    }

    loyaltyAbility(-3) {
        effect = Effects.CreatePredefinedToken("Black Lotus")
    }

    loyaltyAbility(-7) {
        effect = Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
            val cards = gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), Player.You))
            move(cards, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
        }) then Effects.ForEachPlayer(Player.Each, Effects.DrawCards(7))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85f81500-1b1b-47e7-93a1-db5f6de95e87.jpg?1792740014"
    }
}
