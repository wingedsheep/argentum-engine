package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MirrorwoodTreefolk = card("Mirrorwood Treefolk") {
    manaCost = "{3}{G}"
    colorIdentity = "WRG"
    typeLine = "Creature — Treefolk"
    power = 2
    toughness = 4
    oracleText = "{2}{R}{W}: The next time damage would be dealt to this creature this turn, that damage is dealt " +
        "to any target instead."

    activatedAbility {
        cost = Costs.Mana("{2}{R}{W}")
        val recipient = target(Targets.Any)
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Self),
            redirectTo = recipient,
            scope = RedirectScope.NEXT_BATCH
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Arnie Swekel"
        flavorText = "It doesn't need a bite. The bark works just fine."
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba9a1c94-2b7f-4df7-8517-a122616d9ae4.jpg?1783945612"
        ruling("2004-10-04", "If the target creature is not on the battlefield (or is not a creature) at the time the damage would be redirected, then the damage goes on this card.")
        ruling("2004-10-04", "The ability applies to the next time damage is dealt. Normally this means damage from one source at one time, but during combat it is possible for multiple sources to damage the Treefolk at one time, in which case damage from all of those sources is redirected.")
    }
}
