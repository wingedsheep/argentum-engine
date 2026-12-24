package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Bullwhip = card("Bullwhip") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: This artifact deals 1 damage to target creature. That creature attacks this turn if able."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t) then Effects.MarkMustAttackThisTurn(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "132"
        artist = "Brom"
        flavorText = "\"Pain is a crude way to enforce obedience, but it is cheap and plentiful.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff312dd7-456c-4ce5-9614-e2cbe3c2219c.jpg?1783946542"
        ruling("2004-10-04", "If the creature can attack, it must. If it cannot, then nothing happens.")
    }
}
