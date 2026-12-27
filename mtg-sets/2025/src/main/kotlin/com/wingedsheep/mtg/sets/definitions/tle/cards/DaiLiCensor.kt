package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DaiLiCensor = card("Dai Li Censor") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Soldier Advisor"
    power = 2
    toughness = 1
    oracleText = "{1}, Sacrifice another creature: This creature gets +2/+2 until end of turn. Activate only once " +
        "each turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeAnother(GameObjectFilter.Creature))
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "HAIKEI"
        flavorText = "The Dai Li are the cultural authority of Ba Sing Se and guardians of all Earth Kingdom traditions."
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e1b9878-62b4-45eb-943e-0230a6e78764.jpg?1783904827"
    }
}
