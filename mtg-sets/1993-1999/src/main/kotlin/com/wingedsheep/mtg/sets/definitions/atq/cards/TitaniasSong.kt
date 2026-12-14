package com.wingedsheep.mtg.sets.definitions.atq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Titania's Song
 * {3}{G}
 * Enchantment
 * Each noncreature artifact loses all abilities and becomes an artifact creature with power and
 * toughness each equal to its mana value. If this enchantment leaves the battlefield, this effect
 * continues until end of turn.
 *
 * One ability over noncreature artifacts whose effect spans three layers:
 *  - Layer 4 (TYPE): GrantCardType("CREATURE") — makes them creatures (already artifacts).
 *  - Layer 6 (ABILITY): LoseAllAbilities.
 *  - Layer 7b (POWER_TOUGHNESS, SET_VALUES): SetBasePowerToughnessDynamicStatic with each
 *    permanent's own mana value (EffectTarget.AffectedEntity → ManaValue).
 *
 * The [CompositeStaticAbility] is what keeps the artifacts it animated in the set it strips and
 * re-sizes (CR 613.6): after Layer 4 they no longer read "noncreature".
 *
 * The "continues until end of turn" linger is a leaves-the-battlefield self-trigger that replays
 * the same animate-with-ability-removal as one-shot floating effects (Effects.MassAnimate, P/T = mana value)
 * over whatever noncreature artifacts exist when the enchantment leaves.
 */
val TitaniasSong = card("Titania's Song") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Each noncreature artifact loses all abilities and becomes an artifact creature " +
        "with power and toughness each equal to its mana value. If this enchantment leaves the " +
        "battlefield, this effect continues until end of turn."

    val noncreatureArtifacts = GroupFilter(GameObjectFilter.Artifact.notCreature())
    val manaValue: DynamicAmount = DynamicAmounts.manaValueOf(EffectTarget.AffectedEntity)

    staticAbility {
        ability = CompositeStaticAbility(
            listOf(
                GrantCardType(cardType = "CREATURE", filter = noncreatureArtifacts),
                LoseAllAbilities(filter = noncreatureArtifacts),
                SetBasePowerToughnessDynamicStatic(
                    power = manaValue,
                    toughness = manaValue,
                    filter = noncreatureArtifacts
                ),
            )
        )
    }

    // "If this enchantment leaves the battlefield, this effect continues until end of turn."
    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.MassAnimate(
            filter = GameObjectFilter.Artifact.notCreature(),
            power = manaValue,
            toughness = manaValue,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Kerstin Kaman"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/583a53af-2e2a-4f3f-8eab-bd874c6ed80a.jpg?1562913410"
    }
}
