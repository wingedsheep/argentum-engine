package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Blood Cultist — Shards of Alara #157 (canonical printing)
 * {1}{B}{R} · Creature — Human Wizard · 1/1
 *
 * {T}: This creature deals 1 damage to target creature.
 * Whenever a creature dealt damage by this creature this turn dies, put a +1/+1 counter on this
 * creature.
 *
 * The second ability is Sengir Vampire's `Triggers.self.damagedCreatureDies()`, which looks back over
 * the turn's damage record, so the ping and combat damage both count.
 */
val BloodCultist = card("Blood Cultist") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}: This creature deals 1 damage to target creature.\n" +
        "Whenever a creature dealt damage by this creature this turn dies, put a +1/+1 counter on " +
        "this creature."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, creature)
    }

    triggeredAbility {
        trigger = Triggers.self.damagedCreatureDies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "157"
        artist = "Karl Kopinski"
        flavorText = "\"To immortality.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb468da0-b72b-4b46-994a-20677206ffb7.jpg?1783942548"
        ruling(
            "2008-10-01",
            "Each time a creature is put into a graveyard from the battlefield, check whether Blood " +
                "Cultist had dealt any damage to it at any time during that turn. (This includes combat " +
                "damage.) If so, Blood Cultist's second ability will trigger. It doesn't matter who " +
                "controlled the creature or whose graveyard it was put into."
        )
        ruling(
            "2008-10-01",
            "If Blood Cultist and a creature it dealt damage to are both put into a graveyard at the " +
                "same time, Blood Cultist's ability will trigger, but it will do nothing when it resolves."
        )
    }
}
