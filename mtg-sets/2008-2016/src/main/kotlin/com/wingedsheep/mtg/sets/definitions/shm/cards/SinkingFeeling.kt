package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Sinking Feeling — Shadowmoor #51
 * {2}{U} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature doesn't untap during its controller's untap step.
 * Enchanted creature has "{1}, Put a -1/-1 counter on this creature: Untap this creature."
 *
 * Watery Grasp's [AbilityFlag.DOESNT_UNTAP] grant plus Devoted Druid's self-untap, granted to the
 * enchanted creature ([GrantActivatedAbility]): the granted ability's source is the creature, so the
 * -1/-1 counter cost lands on it and only its controller can activate it (2008-05-01 ruling).
 */
val SinkingFeeling = card("Sinking Feeling") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature doesn't untap during its controller's untap step.\n" +
        "Enchanted creature has \"{1}, Put a -1/-1 counter on this creature: Untap this creature.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Composite(
                    Costs.Mana("{1}"),
                    Costs.PutCounterOnSelf(CounterType.MINUS_ONE_MINUS_ONE),
                )
                effect = Effects.Untap(EffectTarget.Self)
                description = "{1}, Put a -1/-1 counter on this creature: Untap this creature."
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Ron Brown"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aac9a8a-7594-4270-a8b6-57b4f8f2a390.jpg?1783942759"
        ruling(
            "2008-05-01",
            "Sinking Feeling grants the untap ability to the creature it's enchanting. Only the " +
                "creature's controller can activate that ability, not Sinking Feeling's controller."
        )
    }
}
