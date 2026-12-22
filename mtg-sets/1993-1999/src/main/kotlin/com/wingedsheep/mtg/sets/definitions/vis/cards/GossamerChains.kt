package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GossamerChains = card("Gossamer Chains") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Return this enchantment to its owner's hand: Prevent all combat damage that would be dealt by " +
        "target unblocked creature this turn."

    activatedAbility {
        cost = Costs.ReturnSelfToHand
        val attacker = target(TargetFilter.Creature.unblocked())
        effect = Effects.PreventAllDamageDealtBy(attacker, scope = PreventionScope.CombatOnly)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Steve Luke"
        flavorText = "\"Harah swung his sword mightily, but still the air held him fast.\"\n—Azeworai, \"Kenechi's Dream\""
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9917a29-c6b4-4e0a-a301-21868bd27e17.jpg?1783947007"
        ruling("2004-10-04", "The return of this card to your hand is part of the activation cost and is paid on activation. You do not have a choice to pay this cost zero times or more than one time in order to multiply the effect.")
        ruling("2004-10-04", "A creature is only considered an “unblocked creature” if it is an attacker during combat after blockers are declared.")
    }
}
