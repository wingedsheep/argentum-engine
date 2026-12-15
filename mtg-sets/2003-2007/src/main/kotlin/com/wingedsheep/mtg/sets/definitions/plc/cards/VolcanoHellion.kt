package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Volcano Hellion
 * {2}{R}{R}
 * Creature — Hellion
 * 6/5
 * This creature has echo {X}, where X is your life total.
 * When this creature enters, it deals an amount of damage of your choice to you and target
 * creature. The damage can't be prevented.
 *
 * The echo is the `echo(…)` DSL's trigger written out by hand, because its cost is a dynamic
 * amount of generic mana — "your life total as the echo trigger resolves" (ruling: not locked in
 * when it enters) — which no fixed [com.wingedsheep.sdk.scripting.costs.PayCost] can carry: the
 * same upkeep trigger and "came under your control since your last upkeep" intervening-if, with
 * [Effects.MayPay] of [Effects.PayDynamicMana] (as cumulative upkeep pays) whose `otherwise`
 * sacrifices it. An unaffordable total skips the question straight to the sacrifice.
 *
 * The enters trigger chooses the number on resolution (any number, 0 allowed) and deals it to
 * you, then to the target, both unpreventable.
 */
val VolcanoHellion = card("Volcano Hellion") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hellion"
    power = 6
    toughness = 5
    oracleText = "This creature has echo {X}, where X is your life total. (At the beginning of your upkeep, " +
        "if this came under your control since the beginning of your last upkeep, sacrifice it unless " +
        "you pay its echo cost.)\n" +
        "When this creature enters, it deals an amount of damage of your choice to you and target " +
        "creature. The damage can't be prevented."

    keywords(Keyword.ECHO)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.All(
            Conditions.SourceInZone(Zone.BATTLEFIELD),
            Conditions.Not(Conditions.SourceMatches(GameObjectFilter.Any.controlledSinceYourLastUpkeep())),
        )
        effect = Effects.MayPay(
            cost = Effects.PayDynamicMana(DynamicAmounts.lifeTotal(Player.You)),
            then = Effects.Nothing,
            otherwise = Effects.SacrificeTarget(EffectTarget.Self),
            descriptionOverride = "Pay echo {X}, where X is your life total, or sacrifice this creature?",
        )
        description = "This creature has echo {X}, where X is your life total. (At the beginning of your " +
            "upkeep, if this came under your control since the beginning of your last upkeep, sacrifice " +
            "it unless you pay its echo cost.)"
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.ChooseNumberThen(
            // "An amount of your choice" is any number; a million stands in for unbounded without
            // letting damage marked on top of it, or a lifelink gain from it, overflow an Int.
            maxValue = 1_000_000,
            prompt = "Choose an amount of damage to deal to you and the target creature",
            then = Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.Controller, cantBePrevented = true) then
                Effects.DealDamage(DynamicAmounts.xValue(), creature, cantBePrevented = true),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/026b1a54-ab62-431d-a23e-5890d3932c7e.jpg?1783943145"
        ruling("2007-02-01", "As Volcano Hellion's \"enters\" ability resolves, you choose a number. Volcano Hellion deals that amount of damage to you and to the targeted creature. You may choose 0.")
        ruling("2007-02-01", "Volcano Hellion's echo cost constantly changes; it's not locked in when it enters. The echo cost you pay is equal to your life total as the echo triggered ability resolves.")
    }
}
