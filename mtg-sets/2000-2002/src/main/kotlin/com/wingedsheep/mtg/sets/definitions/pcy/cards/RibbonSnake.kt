package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RibbonSnake = card("Ribbon Snake") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Snake"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "{2}: This creature loses flying until end of turn. Any player may activate this ability."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.RemoveKeyword(Keyword.FLYING, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Mark Zug"
        flavorText = "All snakes slither. Only this one soars."
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb5135dc-4fc1-48a1-8405-44b2f93a3c21.jpg?1783945788"
    }
}
