package com.wingedsheep.mtg.sets.definitions.ecl.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sygg, Wanderwine Wisdom // Sygg, Wanderbrine Shield
 * {1}{U}
 * Legendary Creature — Merfolk Wizard // Legendary Creature — Merfolk Rogue (transform)
 * 2/2 // 2/2
 *
 * Front — Sygg, Wanderwine Wisdom
 *   Sygg can't be blocked.
 *   Whenever this creature enters or transforms into Sygg, Wanderwine Wisdom, target creature
 *   gains "Whenever this creature deals combat damage to a player or planeswalker, draw a card"
 *   until end of turn.
 *   At the beginning of your first main phase, you may pay {W}. If you do, transform Sygg.
 *
 * Back — Sygg, Wanderbrine Shield
 *   Sygg can't be blocked.
 *   Whenever this creature transforms into Sygg, Wanderbrine Shield, target creature you control
 *   gains protection from each color until your next turn.
 *   At the beginning of your first main phase, you may pay {U}. If you do, transform Sygg.
 */

private val drawOnCombatDamageSpec = Triggers.self.dealsCombatDamage(Recipient.AnyPlayerOrPlaneswalker)

private val SyggWanderbrineShield = card("Sygg, Wanderbrine Shield") {
    manaCost = ""
    typeLine = "Legendary Creature — Merfolk Rogue"
    power = 2
    toughness = 2
    oracleText = "Sygg can't be blocked.\n" +
        "Whenever this creature transforms into Sygg, Wanderbrine Shield, target creature you " +
        "control gains protection from each color until your next turn.\n" +
        "At the beginning of your first main phase, you may pay {U}. If you do, transform Sygg."

    staticAbility {
        ability = CantBeBlocked()
    }

    triggeredAbility {
        trigger = Triggers.self.transforms(true)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantProtectionFromEachColor(t, Duration.UntilYourNextTurn)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{U}"),
            then = Effects.Transform(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Justin Gerard"
        imageUri = "https://cards.scryfall.io/normal/back/7/0/70adc870-f0db-4d4b-863b-673c2c258751.jpg?1759144840"
    }
}

private val SyggWanderwineWisdomFront = card("Sygg, Wanderwine Wisdom") {
    val drawOnCombatDamage = TriggeredAbility.create(
        trigger = drawOnCombatDamageSpec.event,
        binding = drawOnCombatDamageSpec.binding,
        effect = Effects.DrawCards(1)
    )

    manaCost = "{1}{U}"
    typeLine = "Legendary Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "Sygg can't be blocked.\n" +
        "Whenever this creature enters or transforms into Sygg, Wanderwine Wisdom, target " +
        "creature gains \"Whenever this creature deals combat damage to a player or " +
        "planeswalker, draw a card\" until end of turn.\n" +
        "At the beginning of your first main phase, you may pay {W}. If you do, transform Sygg."

    staticAbility {
        ability = CantBeBlocked()
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantTriggeredAbility(
            ability = drawOnCombatDamage,
            target = t,
            duration = Duration.EndOfTurn
        )
    }

    triggeredAbility {
        trigger = Triggers.self.transforms(false)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantTriggeredAbility(
            ability = drawOnCombatDamage,
            target = t,
            duration = Duration.EndOfTurn
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{W}"),
            then = Effects.Transform(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Justin Gerard"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70adc870-f0db-4d4b-863b-673c2c258751.jpg?1759144840"
    }
}

val SyggWanderwineWisdom: CardDefinition = CardDefinition.doubleFacedCreature(
    frontFace = SyggWanderwineWisdomFront,
    backFace = SyggWanderbrineShield
)
