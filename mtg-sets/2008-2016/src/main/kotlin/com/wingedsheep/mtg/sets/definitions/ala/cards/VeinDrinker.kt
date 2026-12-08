package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vein Drinker
 * {4}{B}{B}
 * Creature — Vampire
 * 4/4
 * Flying
 * {R}, {T}: This creature deals damage equal to its power to target creature. That creature deals
 * damage equal to its power to this creature.
 * Whenever a creature dealt damage by this creature this turn dies, put a +1/+1 counter on this
 * creature.
 *
 * The activated ability is Tracker's two-sentence damage exchange, deliberately not
 * `Effects.Fight`: if the Drinker has left the battlefield, it still deals damage equal to its
 * last-known power (ruling); if the target is gone, the single-target ability fizzles and nothing
 * is dealt. The trigger is Sengir Vampire's `damagedCreatureDies()`, which looks back over the
 * turn, so a mutual kill from the exchange still triggers and simply finds no Drinker to grow.
 */
val VeinDrinker = card("Vein Drinker") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "BR"
    typeLine = "Creature — Vampire"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "{R}, {T}: This creature deals damage equal to its power to target creature. That creature " +
        "deals damage equal to its power to this creature.\n" +
        "Whenever a creature dealt damage by this creature this turn dies, put a +1/+1 counter on " +
        "this creature."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val prey = target(TargetFilter.Creature)
        effect = Effects.DealDamage(
            DynamicAmounts.sourcePower(),
            prey,
            damageSource = EffectTarget.Self,
        ) then
            Effects.DealDamage(
                DynamicAmounts.powerOf(prey),
                EffectTarget.Self,
                damageSource = prey,
            )
        description = "{R}, {T}: This creature deals damage equal to its power to target creature. " +
            "That creature deals damage equal to its power to this creature."
    }

    triggeredAbility {
        trigger = Triggers.self.damagedCreatureDies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6402470-d829-4b9a-840c-1f97d6fd786f.jpg?1783942563"
        ruling(
            "2008-10-01",
            "When the first ability resolves, if the targeted creature is no longer on the battlefield, " +
                "the ability doesn't resolve for having no legal targets. No damage is dealt."
        )
        ruling(
            "2008-10-01",
            "When the first ability resolves, if the targeted creature is still on the battlefield but " +
                "Vein Drinker is not, Vein Drinker will still deal damage equal to its power as it last " +
                "existed on the battlefield to the targeted creature."
        )
        ruling(
            "2008-10-01",
            "Each time a creature is put into a graveyard from the battlefield, check whether Vein " +
                "Drinker had dealt damage to it at any time during that turn. If so, Vein Drinker's third " +
                "ability will trigger. It doesn't matter whether the damage was combat damage or not. It " +
                "also doesn't matter who controlled the creature or whose graveyard it was put into."
        )
        ruling(
            "2008-10-01",
            "If Vein Drinker's first ability causes Vein Drinker and the targeted creature to deal lethal " +
                "damage to each other, they'll be destroyed at the same time. Vein Drinker's triggered " +
                "ability will trigger, but it will have been put into a graveyard before it would receive " +
                "any counters. The ability will do nothing when it resolves."
        )
    }
}
