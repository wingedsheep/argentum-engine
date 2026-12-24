package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MasterOfArms = card("Master of Arms") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "{1}{W}: Tap target creature blocking this creature."

    keywords(Keyword.FIRST_STRIKE)
    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val blocker = target(TargetFilter(GameObjectFilter.Creature.blockingSource()))
        effect = Effects.Tap(blocker)
        description = "{1}{W}: Tap target creature blocking this creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Dan Frazier"
        flavorText = "\"Being the best usually means proving it to everyone.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac97ff43-c0b6-4f67-ad09-5ba8710c681a.jpg?1783946746"
        ruling("2011-06-01", "Tapping the blocker does not remove it from combat and does not stop it from dealing or receiving damage.")
    }
}
