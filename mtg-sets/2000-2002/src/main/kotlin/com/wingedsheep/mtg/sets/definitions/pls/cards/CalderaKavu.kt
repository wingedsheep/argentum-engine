package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CalderaKavu = card("Caldera Kavu") {
    manaCost = "{2}{R}"
    colorIdentity = "BRG"
    typeLine = "Creature — Kavu"
    power = 2
    toughness = 2
    oracleText = "{1}{B}: This creature gets +1/+1 until end of turn.\n" +
        "{G}: This creature becomes the color of your choice until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.ChooseColorThen(Effects.ChangeColorToChosen(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Arnie Swekel"
        flavorText = "As powerful and malleable as the molten rock it calls home."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fcad32aa-2ce1-402d-a9d8-ad5c81fe4c5b.jpg?1783945617"
        ruling("2004-10-04", "You choose a color on resolution.")
    }
}
