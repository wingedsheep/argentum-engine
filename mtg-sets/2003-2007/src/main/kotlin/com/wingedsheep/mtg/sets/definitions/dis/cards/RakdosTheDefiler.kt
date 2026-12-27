package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RakdosTheDefiler = card("Rakdos the Defiler") {
    manaCost = "{2}{B}{B}{R}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Demon"
    power = 7
    toughness = 6
    oracleText = "Flying, trample\n" +
        "Whenever Rakdos attacks, sacrifice half the non-Demon permanents you control, rounded up.\n" +
        "Whenever Rakdos deals combat damage to a player, that player sacrifices half the non-Demon permanents " +
        "they control of their choice, rounded up."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    val nonDemon = GameObjectFilter.Permanent.notSubtype(Subtype.DEMON)
    // Read with Player.You bound to the player who sacrifices (countPerPlayer).
    val halfTheirNonDemons = DynamicAmounts.battlefield(Player.You, nonDemon).count() divRoundedUp 2

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Sacrifice(
            filter = nonDemon,
            count = halfTheirNonDemons,
            target = EffectTarget.Controller,
            countPerPlayer = true
        )
        description = "Whenever Rakdos attacks, sacrifice half the non-Demon permanents you control, rounded up."
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Sacrifice(
            filter = nonDemon,
            count = halfTheirNonDemons,
            target = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            countPerPlayer = true
        )
        description = "Whenever Rakdos deals combat damage to a player, that player sacrifices half the non-Demon " +
            "permanents they control of their choice, rounded up."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a4c4be4-06ae-4737-a3b0-818edadaf2e0.jpg?1783943394"
        ruling(
            "2006-05-01",
            "To calculate the number of permanents that must be sacrificed, count the number of permanents the " +
                "affected player controls that don't have the subtype Demon, then divide that number in half and " +
                "round up. For example, a player who controls eleven non-Demon permanents will need to sacrifice " +
                "six of them."
        )
        ruling(
            "2006-05-01",
            "A permanent with the subtype Demon, including Rakdos the Defiler itself, can't be sacrificed this way."
        )
    }
}
