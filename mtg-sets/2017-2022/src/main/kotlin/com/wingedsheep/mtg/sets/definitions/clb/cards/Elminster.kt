package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val Elminster = card("Elminster") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Planeswalker — Elminster"
    oracleText = "Whenever you scry, the next instant or sorcery spell you cast this turn costs {X} less to cast, " +
        "where X is the number of cards looked at while scrying this way.\n" +
        "+2: Draw a card, then scry 2.\n" +
        "−3: Exile the top card of your library. Create a number of 1/1 blue Faerie Dragon creature tokens " +
        "with flying equal to that card's mana value.\n" +
        "Elminster can be your commander."

    startingLoyalty = 5

    triggeredAbility {
        trigger = Triggers.you.scries()
        effect = Effects.ReduceNextSpellCost(DynamicAmounts.triggerScryCount(), GameObjectFilter.Instant or GameObjectFilter.Sorcery)
    }

    loyaltyAbility(2) {
        effect = Effects.DrawCards(1) then Effects.Scry(2)
    }

    loyaltyAbility(-3) {
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.You)), CardDestination.ToZone(Zone.EXILE))
            run(Effects.CreateToken(
                    power = 1, toughness = 1, count = DynamicAmounts.manaValueSumOf(exiled.key),
                    creatureTypes = setOf("Faerie", "Dragon"),
                    colors = setOf(Color.BLUE),
                    keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/6/f/6f1eb498-8496-4234-8e87-78dc3f647534.jpg?1783922323"
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "274"
        artist = "Viktor Titov"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4eac2b49-6cb6-4ff4-8fac-2ba669326640.jpg?1783922693"
    }
}
