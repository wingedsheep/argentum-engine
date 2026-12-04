package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Molten-Tail Masticore
 * {4}
 * Artifact Creature — Masticore
 * 4/4
 * At the beginning of your upkeep, sacrifice this creature unless you discard a card.
 * {4}, Exile a creature card from your graveyard: This creature deals 4 damage to any target.
 * {2}: Regenerate this creature.
 *
 * Masticore's upkeep and regeneration, with the ping replaced by a [Costs.Composite] of mana and
 * [Costs.ExileFromGraveyard] (the Sanctifier of Souls cost shape).
 */
val MoltenTailMasticore = card("Molten-Tail Masticore") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Masticore"
    oracleText = "At the beginning of your upkeep, sacrifice this creature unless you discard a card.\n{4}, Exile a creature card from your graveyard: This creature deals 4 damage to any target.\n{2}: Regenerate this creature."
    power = 4
    toughness = 4

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(cost = Costs.pay.Discard(), suffer = SacrificeSelfEffect)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{4}"),
            Costs.ExileFromGraveyard(1, GameObjectFilter.Creature)
        )
        val t = target(Targets.Any)
        effect = Effects.DealDamage(4, t)
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "177"
        artist = "Whit Brachna"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48311a45-c0e1-4170-8dab-2b3495096c48.jpg?1783941704"
    }
}
