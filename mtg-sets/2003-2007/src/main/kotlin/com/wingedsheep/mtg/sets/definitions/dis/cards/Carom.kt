package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val Carom = card("Carom") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "The next 1 damage that would be dealt to target creature this turn is dealt to another target " +
        "creature instead.\n" +
        "Draw a card."

    spell {
        val shielded = target(TargetFilter.Creature)
        val recipient = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(shielded),
            redirectTo = recipient,
            amount = 1
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Her enemy's strength is her own."
        imageUri = "https://cards.scryfall.io/normal/front/1/8/184e0964-1e04-49f9-bb76-0a6e682c52f5.jpg?1783943449"
        ruling("2006-05-01", "If either target has left the battlefield before the damage would be dealt, that damage isn’t redirected.")
        ruling("2006-05-01", "Carom’s controller draws a card when Carom resolves, not when the damage is redirected.")
    }
}
