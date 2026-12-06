package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quest for Pure Flame
 * {R}
 * Enchantment
 * Whenever a source you control deals damage to an opponent, you may put a quest counter on this
 * enchantment.
 * Remove four quest counters from this enchantment and sacrifice it: If any source you control would
 * deal damage to a permanent or player this turn, it deals double that damage to that permanent or
 * player instead.
 *
 * The sacrifice ability installs the Insult-shaped floating doubler
 * ([Effects.DoubleDamageThisTurn]) scoped to sources you control. Every damage recipient is a
 * permanent or a player, so no recipient narrowing is needed; it outlives the sacrificed Quest, and
 * two activations in one turn quadruple (each doubles once).
 */
val QuestForPureFlame = card("Quest for Pure Flame") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a source you control deals damage to an opponent, you may put a quest counter on this enchantment.\n" +
        "Remove four quest counters from this enchantment and sacrifice it: If any source you control would deal damage to a permanent or player this turn, it deals double that damage to that permanent or player instead."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl()).dealsDamage(Recipient.Opponent)
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.RemoveCounterFromSelf(CounterType.QUEST, 4),
            Costs.SacrificeSelf,
        )
        effect = Effects.DoubleDamageThisTurn(
            EventPattern.DamageEvent(source = GameObjectFilter.Any.youControl())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Cyril Van Der Haegen"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b43ac5a-21b9-4abe-b8be-86b9056ad70d.jpg?1783942140"
        ruling(
            "2009-10-01",
            "The second ability affects all sources you control that would deal damage to a permanent or player at any point in the rest of the turn.",
        )
        ruling(
            "2009-10-01",
            "Both of Quest for Pure Flame's abilities interact with any kind of damage, not just combat damage.",
        )
        ruling(
            "2009-10-01",
            "When the first ability resolves, you may put just one quest counter on Quest for Pure Flame. It doesn't matter how much damage the source dealt.",
        )
        ruling(
            "2009-10-01",
            "The first ability will trigger multiple times if multiple sources you control deal damage to a single opponent at once, or if a single source you control deals damage to multiple opponents at once.",
        )
        ruling(
            "2009-10-01",
            "If you activate the second ability of more than one Quest for Pure Flame in the same turn, the effects are cumulative. Two such effects will cause damage from sources you control to be multiplied by four; three such effects will cause damage from sources you control to be multiplied by eight.",
        )
    }
}
