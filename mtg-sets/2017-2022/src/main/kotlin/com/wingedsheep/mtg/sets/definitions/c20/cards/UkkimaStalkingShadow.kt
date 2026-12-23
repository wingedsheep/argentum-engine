package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val UkkimaStalkingShadow = card("Ukkima, Stalking Shadow") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Whale Wolf"
    power = 2
    toughness = 2
    oracleText = "Partner with Cazur, Ruthless Stalker (When this creature enters, target player may put Cazur into " +
        "their hand from their library, then shuffle.)\n" +
        "Ukkima can't be blocked.\n" +
        "When Ukkima leaves the battlefield, it deals X damage to target player and you gain X life, where " +
        "X is its power."

    keywordAbility(KeywordAbility.partnerWith("Cazur, Ruthless Stalker"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            player.asPlayer,
            Effects.May(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Any.named("Cazur, Ruthless Stalker"),
                    count = 1,
                    destination = SearchDestination.HAND,
                    reveal = true,
                    shuffleAfter = true,
                )
            ),
        )
    }

    flags(AbilityFlag.CANT_BE_BLOCKED)

    triggeredAbility {
        trigger = Triggers.self.leaves()
        val t = target(Targets.Player)
        effect = Effects.DealDamage(DynamicAmounts.triggeringPower(), t) then Effects.GainLife(DynamicAmounts.triggeringPower())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "17"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c44cfa67-6276-4d23-9f25-a0576bfe1d25.jpg?1783931229"
        ruling("2020-04-17", "If the target player is an illegal target by the time Ukkima's last ability tries to resolve, the ability won't resolve. You won't gain any life.")
        ruling("2020-04-17", "Use Ukkima's power as it last existed on the battlefield to determine how much damage it deals and how much life you gain. If that number is negative, it deals no damage and you gain no life.")
        ruling("2020-04-17", "If your life total is brought to 0 or less at the same time that Ukkima is dealt lethal damage, you lose the game before the last ability goes on the stack.")
    }
}
