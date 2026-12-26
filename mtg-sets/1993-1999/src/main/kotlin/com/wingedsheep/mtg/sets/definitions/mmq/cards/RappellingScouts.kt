package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RappellingScouts = card("Rappelling Scouts") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel Scout"
    power = 1
    toughness = 4
    oracleText = "Flying\n" +
        "{2}{W}: This creature gains protection from the color of your choice until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Nelson DeCastro"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/113b8366-e6d0-423e-af4b-52c1e08ed446.jpg?1783945975"
    }
}
