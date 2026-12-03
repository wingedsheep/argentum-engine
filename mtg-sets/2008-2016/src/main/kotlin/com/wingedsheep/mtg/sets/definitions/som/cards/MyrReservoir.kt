package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Myr Reservoir — Scars of Mirrodin #183
 * {3} · Artifact
 *
 * {T}: Add {C}{C}. Spend this mana only to cast Myr spells or activate abilities of Myr.
 * {3}, {T}: Return target Myr card from your graveyard to your hand.
 *
 * "Myr card" is a bare tribal noun, so the target is any card with the subtype, not only a
 * creature card ([TargetFilter.CardInGraveyard] + `withSubtype`).
 */
val MyrReservoir = card("Myr Reservoir") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add {C}{C}. Spend this mana only to cast Myr spells or activate abilities of Myr.\n" +
        "{3}, {T}: Return target Myr card from your graveyard to your hand."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(
            amount = 2,
            restriction = ManaRestriction.SubtypeSpellsOrAbilitiesOnly("Myr")
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val t = target(TargetFilter.CardInGraveyard.withSubtype("Myr").ownedByYou())
        effect = Effects.ReturnToHand(t)
        description = "{3}, {T}: Return target Myr card from your graveyard to your hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "Jung Park"
        flavorText = "A mana well as bottomless as the myr are tireless."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60678391-44b2-4525-94dc-ffc5a433b79b.jpg?1783941702"
    }
}
