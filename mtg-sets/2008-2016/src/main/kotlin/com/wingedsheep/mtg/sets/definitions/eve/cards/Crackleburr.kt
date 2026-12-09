package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Crackleburr
 * {1}{U/R}{U/R}
 * Creature — Elemental
 * 2/2
 * {U/R}{U/R}, {T}, Tap two untapped red creatures you control: This creature deals 3 damage to any target.
 * {U/R}{U/R}, {Q}, Untap two tapped blue creatures you control: Return target creature to its owner's hand.
 *
 * - Both creature costs use `excludeSelf = true`: Crackleburr is itself blue and red, but it is
 *   already turned by its own {T}/{Q}, so it can never also be one of the "two" (the ruling: "you'll
 *   need Crackleburr plus two other creatures").
 * - {Q} is [Costs.Untap], gated by summoning sickness (CR 302.6); the two other creatures are tapped
 *   or untapped by [Costs.TapPermanents] / [Costs.UntapPermanents], which summoning sickness doesn't touch.
 */
val Crackleburr = card("Crackleburr") {
    manaCost = "{1}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 2
    oracleText = "{U/R}{U/R}, {T}, Tap two untapped red creatures you control: This creature deals 3 damage to any target.\n" +
        "{U/R}{U/R}, {Q}, Untap two tapped blue creatures you control: Return target creature to its owner's hand. ({Q} is the untap symbol.)"

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{U/R}{U/R}"),
            Costs.Tap,
            Costs.TapPermanents(2, GameObjectFilter.Creature.withColor(Color.RED), excludeSelf = true)
        )
        val victim = target(Targets.Any)
        effect = Effects.DealDamage(3, victim)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{U/R}{U/R}"),
            Costs.Untap,
            Costs.UntapPermanents(2, GameObjectFilter.Creature.withColor(Color.BLUE), excludeSelf = true)
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2be19f23-5db4-4d50-a9d7-622e247ff0ab.jpg?1783942672"
        ruling("2008-08-01", "To activate either ability, you'll need Crackleburr plus two other creatures. Crackleburr must have been under your control since your most recent turn began (or have haste), but the other two creatures don't.")
        ruling("2008-08-01", "If the permanent is already untapped, you can't activate its {Q} ability. That's because you can't pay the \"Untap this permanent\" cost.")
    }
}
