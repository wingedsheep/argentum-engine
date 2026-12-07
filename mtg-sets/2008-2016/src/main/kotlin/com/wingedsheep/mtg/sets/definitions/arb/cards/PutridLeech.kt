package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Putrid Leech
 * {B}{G}
 * Creature — Zombie Leech
 * 2/2
 * Pay 2 life: This creature gets +2/+2 until end of turn. Activate only once each turn.
 */
val PutridLeech = card("Putrid Leech") {
    manaCost = "{B}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Zombie Leech"
    power = 2
    toughness = 2
    oracleText = "Pay 2 life: This creature gets +2/+2 until end of turn. Activate only once each turn."

    activatedAbility {
        cost = Costs.PayLife(2)
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "Dave Allsop"
        flavorText = "It reacted to Naya's overabundant food supply by growing additional mouths."
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aaa47568-5668-4a9f-ad1c-9a13010ffc2b.jpg"
    }
}
