package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Resuscitate = card("Resuscitate") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Until end of turn, creatures you control gain \"{1}: Regenerate this creature.\""

    spell {
        effect = Effects.GrantActivatedAbilityToGroup(
            ability = grantedActivatedAbility {
                cost = Costs.Mana("{1}")
                effect = Effects.Regenerate(EffectTarget.Self)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Rebecca Guay"
        flavorText = "\"It is the art of convincing someone to live.\"\n—Orim, Samite healer"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5707560-fcc6-4aca-adce-d41de45f37e8.jpg?1783946503"
        ruling("2004-10-04", "Only grants the ability to creatures you control when this spell resolves. Ones entering later in the turn do not get it.")
    }
}
