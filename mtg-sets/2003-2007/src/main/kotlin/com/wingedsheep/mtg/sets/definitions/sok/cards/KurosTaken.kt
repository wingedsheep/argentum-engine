package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KurosTaken = card("Kuro's Taken") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat Samurai"
    power = 1
    toughness = 1
    oracleText = "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "{1}{B}: Regenerate this creature."

    keywordAbility(KeywordAbility.bushido(1))

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Puddnhead"
        flavorText = "Simple bargains are the most tempting, and oni bargains are the simplest of all: eternal life for eternal service."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e301a46-f321-4fa6-a8c4-08dd4079a458.jpg?1783944153"
    }
}
