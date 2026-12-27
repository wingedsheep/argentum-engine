package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SakashimaTheImpostor = card("Sakashima the Impostor") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 1
    oracleText = "You may have Sakashima the Impostor enter as a copy of any creature on the battlefield, except its name is Sakashima the Impostor, it's legendary in addition to its other types, and it has \"{2}{U}{U}: Return Sakashima the Impostor to its owner's hand at the beginning of the next end step.\""

    replacementEffect(
        EntersAsCopy(
            exceptions = CopyExceptions(
                nameOverride = "Sakashima the Impostor",
                addedSupertypes = setOf(Supertype.LEGENDARY),
                addedActivatedAbilities = listOf(
                    grantedActivatedAbility {
                        cost = Costs.Mana("{2}{U}{U}")
                        effect = Effects.CreateDelayedTrigger(
                            step = Step.END,
                            effect = Effects.ReturnToHand(EffectTarget.Self)
                        )
                    }
                )
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61dc2f54-3637-4caa-9741-36ff14dc5527.jpg?1783944160"
        ruling("2005-06-01", "If there is no creature on the battlefield or if you don't choose a creature as Sakashima enters, Sakashima remains a 3/1 Human Rogue.")
        ruling("2005-06-01", "Sakashima must be on the battlefield at the end of turn in order to return to hand. If Sakashima leaves the battlefield after the ability is activated but before the at-end-of-turn ability resolves, the ability does nothing.")
        ruling("2005-06-01", "Sakashima doesn't get the return to hand ability unless a creature is copied as Sakashima enters. Sakashima can't copy itself because the choice is made as part of the event that puts it onto the battlefield, and whatever will be copied must already be on the battlefield.")
    }
}
