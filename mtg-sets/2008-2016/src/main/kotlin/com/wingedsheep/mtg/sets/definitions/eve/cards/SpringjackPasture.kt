package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.ManaColorSet

/**
 * Springjack Pasture
 * Land
 *
 * {T}: Add {C}.
 * {4}, {T}: Create a 0/1 white Goat creature token.
 * {T}, Sacrifice X Goats: Add X mana of any one color. You gain X life.
 *
 * "Sacrifice X Goats" is [Costs.SacrificePermanents] with `minCount = 0`: the number of Goats chosen
 * as the cost *is* X (CR 601.2b — a variable defined by a cost choice is announced as the ability is
 * activated), and both the mana and the life read it as `DynamicAmounts.xValue()`. Sacrificing none
 * is legal and produces nothing. Any Goat you control may be sacrificed, not only this land's — and
 * the source itself is never a Goat, so it can't be one of them.
 *
 * The third ability is a mana ability (CR 605.1a: no target, could add mana, not a loyalty
 * ability) — the life gain included, it doesn't use the stack and can't be responded to.
 */
val SpringjackPasture = card("Springjack Pasture") {
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{4}, {T}: Create a 0/1 white Goat creature token.\n" +
        "{T}, Sacrifice X Goats: Add X mana of any one color. You gain X life."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 0,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Goat")
        )
        description = "{4}, {T}: Create a 0/1 white Goat creature token."
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.SacrificePermanents(GameObjectFilter.Permanent.withSubtype("Goat"), minCount = 0)
        )
        effect = Effects.AddManaOfChoice(ManaColorSet.AnyColor, DynamicAmounts.xValue()) then
            Effects.GainLife(DynamicAmounts.xValue())
        manaAbility = true
        timing = TimingRule.ManaAbility
        description = "{T}, Sacrifice X Goats: Add X mana of any one color. You gain X life."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "179"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c02df7f4-c664-48bd-9508-f0b4298b1ef8.jpg?1783942654"

        ruling("2008-08-01", "If you sacrifice no Goats, you'll produce no mana and you'll gain no life.")
        ruling("2008-08-01", "You can sacrifice any Goats you control to activate the third ability, not just Goats created by Springjack Pasture.")
        ruling("2008-08-01", "Springjack Pasture's last ability is a mana ability. The whole ability — including the life gain — doesn't use the stack and therefore can't be responded to.")
    }
}
