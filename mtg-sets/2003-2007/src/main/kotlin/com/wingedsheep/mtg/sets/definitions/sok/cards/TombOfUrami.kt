package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TombOfUrami = card("Tomb of Urami") {
    colorIdentity = "B"
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {B}. Tomb of Urami deals 1 damage to you if you don't control an Ogre.\n" +
        "{2}{B}{B}, {T}, Sacrifice all lands you control: Create Urami, a legendary 5/5 black Demon Spirit creature token with flying."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK) then Effects.If(
            Conditions.Not(Conditions.ControlPermanentOfType(Subtype("Ogre"))),
            Effects.DealDamage(1, EffectTarget.Controller)
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{B}{B}"),
            Costs.Tap,
            AbilityCost.Atom(CostAtom.SacrificeAll(GameObjectFilter.Land))
        )
        effect = Effects.CreateToken(
            name = "Urami",
            legendary = true,
            power = 5,
            toughness = 5,
            creatureTypes = setOf("Demon", "Spirit"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.FLYING)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "165"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90fedf90-825c-4814-8f0d-170f537db44c.jpg?1783944128"
        ruling("2005-06-01", "Activating Tomb of Urami’s second ability requires sacrificing all lands you control, including Tomb of Urami.")
    }
}
