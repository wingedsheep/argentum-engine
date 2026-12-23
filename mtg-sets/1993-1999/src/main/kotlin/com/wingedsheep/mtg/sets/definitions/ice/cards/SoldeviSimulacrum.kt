package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoldeviSimulacrum = card("Soldevi Simulacrum") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Soldier"
    power = 2
    toughness = 4
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "{1}: This creature gets +1/+0 until end of turn."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "339"
        artist = "Dan Frazier"
        flavorText = "They look human— until they bleed."
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fabc7b6-e766-4e3c-816e-04cfeceaff09.jpg?1783947455"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it's not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can't be made. For example, if a permanent with \"cumulative upkeep {1}\" has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
