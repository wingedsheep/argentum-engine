package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient

val MalcolmKeenEyedNavigator = card("Malcolm, Keen-Eyed Navigator") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Siren Pirate"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever one or more Pirates you control deal damage to your opponents, you create a Treasure " +
        "token for each opponent dealt damage. (It's an artifact with \"{T}, Sacrifice this token: Add one " +
        "mana of any color.\")\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Pirate").youControl()).dealsDamage(Recipient.Opponent, batch = true)
        effect = Effects.CreateTreasure(DynamicAmounts.playersDealtDamageThisWay())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbc3bbda-a4bc-4302-a3fc-b1c89f0f5461.jpg?1783928857"
        ruling("2020-11-10", "Malcolm's triggered ability will trigger even if Pirates you control deal damage to only a single opponent. A single Treasure for you. Yarrr.")
        ruling("2020-11-10", "Malcolm's triggered ability considers all damage dealt by Pirates you control to opponents, not just combat damage.")
        ruling("2025-06-06", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Bruse Tarl and Ishai are your commanders, your deck may contain cards with red, white, and/or blue in their color identity, but not cards with green or black.")
        ruling("2025-06-06", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2025-06-06", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2025-06-06", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2025-06-06", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2025-06-06", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2025-06-06", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
    }
}
