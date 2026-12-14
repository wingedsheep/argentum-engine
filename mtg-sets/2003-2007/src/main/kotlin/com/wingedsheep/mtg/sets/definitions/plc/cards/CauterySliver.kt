package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPermanentOrPlayer

/**
 * Cautery Sliver
 * {R}{W}
 * Creature — Sliver
 * 2/2
 * All Slivers have "{1}, Sacrifice this permanent: This permanent deals 1 damage to any target."
 * All Slivers have "{1}, Sacrifice this permanent: Prevent the next 1 damage that would be dealt to
 * target player, planeswalker, or Sliver creature this turn."
 *
 * The damage can hit any target, but the prevention can't target a non-Sliver creature.
 */
val CauterySliver = card("Cautery Sliver") {
    manaCost = "{R}{W}"
    colorIdentity = "RW"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Slivers have \"{1}, Sacrifice this permanent: This permanent deals 1 damage to any target.\"\n" +
        "All Slivers have \"{1}, Sacrifice this permanent: Prevent the next 1 damage that would be dealt to target player, planeswalker, or Sliver creature this turn.\""

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf),
                effect = Effects.DealDamage(1, EffectTarget.BoundVariable("target")),
                targetRequirements = listOf(AnyTarget(id = "target"))
            ),
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf),
                effect = Effects.PreventNextDamage(1, EffectTarget.BoundVariable("target")),
                targetRequirements = listOf(
                    TargetPermanentOrPlayer(
                        id = "target",
                        permanentFilter = TargetFilter(
                            GameObjectFilter.Planeswalker or
                                GameObjectFilter.Creature.withSubtype(Subtype.SLIVER)
                        ),
                        descriptionOverride = "target player, planeswalker, or Sliver creature"
                    )
                )
            ),
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "154"
        artist = "Dany Orizio"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91da31d4-6616-4d61-82b7-52954162fe4d.jpg?1783943135"
        ruling("2013-07-01", "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit.")
        ruling("2013-07-01", "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures.")
        ruling("2007-02-01", "Note that the first ability can affect any kind of creature, but the second ability can affect only Slivers. Both abilities can affect players.")
    }
}
