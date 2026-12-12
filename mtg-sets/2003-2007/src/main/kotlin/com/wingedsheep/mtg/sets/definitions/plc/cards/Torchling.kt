package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ChangedTargets
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Torchling
 * {3}{R}{R}
 * Creature — Shapeshifter
 * 3/3
 *
 * {R}: Untap this creature.
 * {R}: Target creature blocks this creature this turn if able.
 * {R}: Change the target of target spell that targets only this creature.
 * {1}: This creature gets +1/-1 until end of turn.
 * {1}: This creature gets -1/+1 until end of turn.
 *
 * The third ability takes a spell that names Torchling several times (Seeds of Strength); every
 * target then changes to the same new one, which must be legal for each of them (rulings).
 */
val Torchling = card("Torchling") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Shapeshifter"
    power = 3
    toughness = 3
    oracleText = "{R}: Untap this creature.\n" +
        "{R}: Target creature blocks this creature this turn if able.\n" +
        "{R}: Change the target of target spell that targets only this creature.\n" +
        "{1}: This creature gets +1/-1 until end of turn.\n" +
        "{1}: This creature gets -1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.Untap(EffectTarget.Self)
    }
    activatedAbility {
        cost = Costs.Mana("{R}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.ForceBlock(creature)
        description = "{R}: Target creature blocks this creature this turn if able."
    }
    activatedAbility {
        cost = Costs.Mana("{R}")
        target(TargetFilter.SpellOnStack.targetsOnly(GameObjectFilter.Permanent.sourceItself()))
        effect = Effects.ChangeTarget(changes = ChangedTargets.ALL)
        description = "{R}: Change the target of target spell that targets only this creature."
    }
    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ModifyStats(1, -1, EffectTarget.Self)
    }
    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ModifyStats(-1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d9bee9f-701b-433e-b0c3-9bf00f598aa9.jpg?1783943146"
    }
}
