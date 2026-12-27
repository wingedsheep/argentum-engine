package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Brightling = card("Brightling") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Shapeshifter"
    power = 3
    toughness = 3
    oracleText = "{W}: This creature gains vigilance until end of turn.\n" +
        "{W}: This creature gains lifelink until end of turn.\n" +
        "{W}: Return this creature to its owner's hand.\n" +
        "{1}: This creature gets +1/-1 or -1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.GrantKeyword(Keyword.LIFELINK, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ChooseAction(listOf(
            EffectChoice("+1/-1", Effects.ModifyStats(1, -1, EffectTarget.Self)),
            EffectChoice("-1/+1", Effects.ModifyStats(-1, 1, EffectTarget.Self))
        ))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "25"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b11d200b-4bf0-4510-8bdb-9de310516286.jpg?1783934871"
        ruling("2018-06-08", "Multiple instances of lifelink on the same creature are redundant.")
        ruling("2018-06-08", "If you activate Brightling's last ability, you don't choose whether Brightling gets +1/-1 or -1/+1 until that ability resolves.")
    }
}
