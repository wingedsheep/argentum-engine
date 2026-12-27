package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GracefulAntelope = card("Graceful Antelope") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Antelope"
    power = 1
    toughness = 4
    oracleText = "Plainswalk (This creature can't be blocked as long as defending player controls a Plains.)\n" +
        "Whenever this creature deals combat damage to a player, you may have target land become a Plains " +
        "until this creature leaves the battlefield."

    keywords(Keyword.PLAINSWALK)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.Land)
        effect = Effects.May(
            Effects.SetLandType("Plains", t, Duration.WhileSourceOnBattlefield())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/948f0d9d-4e05-48b4-8652-1f8f41d35563.jpg?1783945277"
    }
}
