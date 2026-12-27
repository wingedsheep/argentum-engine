package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder

val ElderPineOfJukai = card("Elder Pine of Jukai") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "Whenever you cast a Spirit or Arcane spell, reveal the top three cards of your library. Put all land cards revealed this way into your hand and the rest on the bottom of your library in any order.\n" +
        "Soulshift 2 (When this creature dies, you may return target Spirit card with mana value 2 or less from your graveyard to your hand.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Patterns.Library.revealTopPutAllMatchingToHand(
            count = 3,
            filter = GameObjectFilter.Land,
            restOrder = CardOrder.ControllerChooses
        )
    }

    soulshift(2)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51c3e47b-a788-46b7-bf15-1216692e637a.jpg?1783944139"
    }
}
