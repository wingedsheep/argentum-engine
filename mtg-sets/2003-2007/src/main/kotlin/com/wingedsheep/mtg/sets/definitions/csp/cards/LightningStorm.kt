package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lightning Storm — Coldsnap #89
 * {1}{R}{R} · Instant · Uncommon
 *
 * Lightning Storm deals X damage to any target, where X is 3 plus the number of charge counters on
 * Lightning Storm.
 * Discard a land card: Put two charge counters on Lightning Storm. You may choose a new target for
 * it. Any player may activate this ability but only if Lightning Storm is on the stack.
 *
 * "Only if Lightning Storm is on the stack" is the zone the ability works from. The player who
 * activated it chooses the new target, which must be legal for the spell's own controller.
 */
val LightningStorm = card("Lightning Storm") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Lightning Storm deals X damage to any target, where X is 3 plus the number of charge counters on Lightning Storm.\n" +
        "Discard a land card: Put two charge counters on Lightning Storm. You may choose a new target for it. Any player may activate this ability but only if Lightning Storm is on the stack."

    spell {
        val any = target(Targets.Any)
        effect = Effects.DealDamage(3 + DynamicAmounts.countersOnSelf(CounterType.CHARGE), any)
    }

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Land)
        activateFromZone = Zone.STACK
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
        effect = Effects.AddCounters(CounterType.CHARGE, 2, EffectTarget.Self) then
            Effects.ChangeTriggeringObjectTargets(spell = EffectTarget.Self)
        description = "Discard a land card: Put two charge counters on Lightning Storm. You may choose a new target for it."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9c0388e-a04c-4757-a06d-8e8046f5a783.jpg?1783943338"
        ruling("2006-07-15", "Lightning Storm has an activated ability that can be activated only while the spell is on the stack. Any player may activate that ability. When the ability is activated, it goes on the stack on top of Lightning Storm. When the ability resolves, the Lightning Storm spell is affected.")
        ruling("2006-07-15", "When you cast Lightning Storm, you immediately have a chance to activate its ability since you'll have priority. If you don't, and all other players pass, the spell will resolve. You won't receive priority again — and thus won't get another chance to activate its ability — unless someone else activates Lightning Storm's activated ability, casts some other spell, or activates some other ability.")
        ruling("2006-07-15", "After an instance of Lightning Storm's activated ability resolves, the active player (not Lightning Storm's controller) receives priority.")
        ruling("2006-07-15", "When Lightning Storm's activated ability resolves, if there are no other legal targets to choose for the Lightning Storm spell, you must leave the target the same, even if it's now an illegal target.")
        ruling("2006-07-15", "When Lightning Storm leaves the stack, its charge counters go away.")
    }
}
