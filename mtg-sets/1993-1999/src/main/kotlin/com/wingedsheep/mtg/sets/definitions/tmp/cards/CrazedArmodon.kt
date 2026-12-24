package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CrazedArmodon = card("Crazed Armodon") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    power = 3
    toughness = 3
    oracleText = "{G}: This creature gets +3/+0 and gains trample until end of turn. Destroy this creature at the " +
        "beginning of the next end step. Activate only once each turn."

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.ModifyStats(3, 0, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Destroy(EffectTarget.Self))
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "220"
        artist = "Gary Leach"
        flavorText = "These are its last days. Mourning is over. Rage remains."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b83e4b36-57c1-493d-ab79-52075990b2d5.jpg?1783946619"
    }
}
