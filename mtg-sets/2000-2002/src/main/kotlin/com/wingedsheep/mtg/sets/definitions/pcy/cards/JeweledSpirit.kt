package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JeweledSpirit = card("Jeweled Spirit") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Sacrifice two lands: This creature gains protection from artifacts or from the color of your " +
        "choice until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.SacrificeMultiple(2, GameObjectFilter.Land)
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice(
                    label = "Protection from artifacts",
                    effect = Effects.GrantProtectionFromCardType(CardType.ARTIFACT, EffectTarget.Self)
                ),
                EffectChoice(
                    label = "Protection from the color of your choice",
                    effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(EffectTarget.Self))
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Christopher Moeller"
        flavorText = "As he knows all the world completely, the world refuses him harm."
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0d3e681-bd4b-41e9-8db4-083172f3caad.jpg?1783945797"
        ruling("2004-10-04", "You choose the color (or artifacts) on resolution.")
    }
}
