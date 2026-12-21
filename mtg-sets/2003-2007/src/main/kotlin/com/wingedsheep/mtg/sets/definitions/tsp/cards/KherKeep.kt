package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Kher Keep — Time Spiral #275
 * Legendary Land
 *
 * {T}: Add {C}.
 * {1}{R}, {T}: Create a 0/1 red Kobold creature token named Kobolds of Kher Keep.
 *
 * The token is *named* — `name = "Kobolds of Kher Keep"` — so name-keyed cards such as Rohgahh of
 * Kher Keep ("creatures you control named Kobolds of Kher Keep get +2/+2") see it. Without it the
 * executor would name the token "Kobold Token". Art resolves through the token-art layers (the
 * minting set's `tokenArt`, then the generic Kobold entry), so no `imageUri` is baked in here.
 */
val KherKeep = card("Kher Keep") {
    manaCost = ""
    colorIdentity = "R"
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}{R}, {T}: Create a 0/1 red Kobold creature token named Kobolds of Kher Keep."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 0,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf(Subtype.KOBOLD.value),
            name = "Kobolds of Kher Keep",
        )
        description = "Create a 0/1 red Kobold creature token named Kobolds of Kher Keep."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "275"
        artist = "Paolo Parente"
        flavorText = "\"They're still here?! The cockroach may have finally met its match.\"\n—Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dde3b332-5bc3-47bc-ba24-5437f04c21a0.jpg?1783943194"
    }
}
