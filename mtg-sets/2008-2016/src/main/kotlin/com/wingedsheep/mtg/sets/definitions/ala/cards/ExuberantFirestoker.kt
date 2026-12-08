package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Exuberant Firestoker — Shards of Alara #99 (canonical printing)
 * {2}{R} · Creature — Human Druid Shaman · 1/1
 *
 * At the beginning of your end step, if you control a creature with power 5 or greater, you may
 * have this creature deal 2 damage to target player or planeswalker.
 * {T}: Add {C}.
 *
 * The "if" is an intervening-if (CR 603.4): checked as the end step begins and again on resolution,
 * so it rides on `interveningIf` rather than an `Effects.If` inside the effect.
 */
val ExuberantFirestoker = card("Exuberant Firestoker") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Druid Shaman"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your end step, if you control a creature with power 5 or greater, " +
        "you may have this creature deal 2 damage to target player or planeswalker.\n{T}: Add {C}."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouControl(GameObjectFilter.Creature.powerAtLeast(5))
        optional = true
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(2, t)
        description = "At the beginning of your end step, if you control a creature with power 5 or greater, " +
            "you may have this creature deal 2 damage to target player or planeswalker."
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "The artistry of Etlan's firedancers is more spectacular when behemoths join in."
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5c08845-d195-447e-9e4d-020dcab5f80f.jpg?1783942561"
        ruling(
            "2008-10-01",
            "The first ability has an “intervening ‘if’ clause.” That means (1) the ability " +
                "won’t trigger at all unless you control a creature with power 5 or greater as your end step " +
                "begins, and (2) the ability will do nothing if you don’t control a creature with power 5 or " +
                "greater by the time it resolves. (It doesn’t have to be the same creature as the one that " +
                "allowed the ability to trigger.) Power-boosting effects that last “until end of turn” " +
                "will still be in effect when this kind of ability triggers and resolves. An ability like this " +
                "will trigger a maximum of once per turn, no matter how many applicable creatures you control."
        )
    }
}
