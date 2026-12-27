package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Windreaver = card("Windreaver") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Elemental"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "{W}: This creature gains vigilance until end of turn.\n" +
        "{W}: This creature gets +0/+1 until end of turn.\n" +
        "{U}: Switch this creature's power and toughness until end of turn.\n" +
        "{U}: Return this creature to its owner's hand."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.SwitchPowerToughness(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91af5727-5348-4e2e-8a00-10f6983edce8.jpg?1783943392"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
