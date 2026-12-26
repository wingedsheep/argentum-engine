package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZerapaMinotaur = card("Zerapa Minotaur") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur"
    power = 3
    toughness = 3
    oracleText = "First strike\n" +
        "{2}: This creature loses first strike until end of turn. Any player may activate this ability."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.RemoveKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "108"
        artist = "Mark Zug"
        flavorText = "There's no difference between bone and crystal when it's piercing your throat."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55a8e1ce-e394-48d6-938a-aa76c0273abe.jpg?1783945774"
    }
}
