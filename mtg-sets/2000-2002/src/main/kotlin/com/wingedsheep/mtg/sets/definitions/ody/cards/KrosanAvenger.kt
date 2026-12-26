package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KrosanAvenger = card("Krosan Avenger") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 3
    toughness = 1
    oracleText = "Trample\n" +
        "Threshold — {1}{G}: Regenerate this creature. Activate only if there are seven or more cards in " +
        "your graveyard."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "247"
        artist = "D. Alexander Gregory"
        flavorText = "She'd have a fearsome reputation if she left any survivors."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0afd6911-32b5-410a-afb0-fd3d2996fe59.jpg?1783945216"
    }
}
