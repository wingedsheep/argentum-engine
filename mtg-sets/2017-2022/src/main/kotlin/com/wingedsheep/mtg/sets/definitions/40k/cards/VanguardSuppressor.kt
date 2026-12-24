package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mechanics.squad
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

val VanguardSuppressor = card("Vanguard Suppressor") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Astartes Warrior"
    power = 3
    toughness = 2
    oracleText = "Squad {2} (As an additional cost to cast this spell, you may pay {2} any number of times. When " +
        "this creature enters, create that many tokens that are copies of it.)\n" +
        "Flying\n" +
        "Suppressing Fire — Whenever this creature deals combat damage to a player, draw a card."

    squad("{2}")

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Fajareka Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/3331d7dd-95c8-4813-a1eb-3966a2c08502.jpg?1783920932"
        ruling("2022-10-07", "If the spell is countered, the squad ability will not trigger, and no tokens will be created.")
        ruling("2022-10-07", "You may pay the squad cost any number of times. You will get a token that is a copy of that permanent for each time you paid the squad cost.")
        ruling("2022-10-07", "The tokens created by the squad ability aren't \"cast,\" so any abilities that trigger when a spell is cast won't trigger for the copies.")
        ruling("2022-10-07", "If, for some reason, the creature doesn't have the squad ability when it's on the battlefield, the ability won't trigger, even if you've paid the squad cost one or more times.")
    }
}
