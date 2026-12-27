package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AssassinInitiate = card("Assassin Initiate") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 1
    toughness = 1
    oracleText = "{1}: This creature gains your choice of flying, deathtouch, or lifelink until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ChooseAction(listOf(
            EffectChoice("Flying", Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)),
            EffectChoice("Deathtouch", Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.Self)),
            EffectChoice("Lifelink", Effects.GrantKeyword(Keyword.LIFELINK, EffectTarget.Self))
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Mandy Jurgens"
        flavorText = "\"For a secret brotherhood, you certainly do get a lot of new recruits.\"\n—Leonardo, to Ezio"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3ce4e330-d878-48f3-b9fe-3158d69f2da2.jpg?1783910982"
    }
}
