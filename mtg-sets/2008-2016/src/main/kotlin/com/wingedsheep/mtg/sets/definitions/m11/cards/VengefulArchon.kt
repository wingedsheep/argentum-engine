package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Vengeful Archon
 * {4}{W}{W}{W}
 * Creature — Archon
 * 7/7
 * Flying
 * {X}: Prevent the next X damage that would be dealt to you this turn. If damage is prevented this
 * way, this creature deals that much damage to target player or planeswalker.
 *
 * The Divine Deflection shape on an activated ability: an X-point shield on you whose reaction is
 * part of the prevention (not a redirection), dealing the prevented amount from the Archon to the
 * target chosen on activation.
 */
val VengefulArchon = card("Vengeful Archon") {
    manaCost = "{4}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Archon"
    power = 7
    toughness = 7
    oracleText = "Flying\n{X}: Prevent the next X damage that would be dealt to you this turn. If damage is " +
        "prevented this way, this creature deals that much damage to target player or planeswalker."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{X}")
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.PreventDamage(
            amount = DynamicAmounts.xValue(),
            onPrevented = Effects.DealDamage(DynamicAmounts.preventedDamage(), victim),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a505d07f-61cf-4b00-a1d5-028747899eaa.jpg?1783941830"
        ruling(
            "2010-08-15",
            "Vengeful Archon's ability doesn't have you choose a source of damage. It will apply to the next X " +
                "damage you would be dealt that turn, regardless of where that damage comes from. It doesn't matter " +
                "whether the damage would all be dealt at the same time."
        )
        ruling(
            "2010-08-15",
            "The effect of Vengeful Archon's ability is not a redirection effect. If it prevents damage, Vengeful " +
                "Archon (not the source of that damage) deals damage to the targeted player as part of that " +
                "prevention effect."
        )
    }
}
