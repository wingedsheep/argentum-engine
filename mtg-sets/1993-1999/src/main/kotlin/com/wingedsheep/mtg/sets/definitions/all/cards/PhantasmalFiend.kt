package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhantasmalFiend = card("Phantasmal Fiend") {
    manaCost = "{3}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 5
    oracleText = "{B}: This creature gets +1/-1 until end of turn.\n" +
        "{1}{U}: Switch this creature's power and toughness until end of turn."

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ModifyStats(1, -1, EffectTarget.Self)
        description = "{B}: This creature gets +1/-1 until end of turn."
    }

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        effect = Effects.SwitchPowerToughness(EffectTarget.Self)
        description = "{1}{U}: Switch this creature's power and toughness until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57a"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a05d428-7c70-4813-8e6c-20278cc0b0bd.jpg?1783947183"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
        ruling("2008-10-01", "Effects that switch power and toughness are always applied last when determining a creature's power and toughness, even if other power/toughness-changing effects are created later in the turn. For example, if you activate Phantasmal Fiend's first ability, it will become 2/4. Then if you activate its second ability, it will become 4/2. Then if you activate its first ability again, it will become 3/3.")
        ruling("2005-11-01", "Note that the wording \"Effects that alter the creature's power alter its toughness instead, and vice versa, this turn\" has been removed.")
    }
}
