package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TerisiaresDevastation = card("Terisiare's Devastation") {
    manaCost = "{X}{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You lose X life and create X tapped Powerstone tokens. Then all creatures get -1/-1 until end of " +
        "turn for each artifact you control. (The tokens are artifacts with \"{T}: Add {C}. This mana can't " +
        "be spent to cast a nonartifact spell.\")"

    spell {
        val penalty = -DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count()
        effect = Effects.LoseLife(DynamicAmounts.castX(), EffectTarget.Controller) then
            Effects.CreatePowerstone(DynamicAmounts.castX(), tapped = true) then
            Patterns.Group.modifyStatsForAll(penalty, penalty, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Bram Sels"
        flavorText = "In the end, the war had no winner."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/494a9b67-cfd8-44cd-adbb-8e8a9eeca0d4.jpg?1783919721"
        ruling("2022-10-14", "Although all the cards in The Brothers’ War that create Powerstone tokens create a tapped Powerstone token, entering the battlefield tapped isn’t part of the token’s definition. Notably, if you create a token that is a copy of a Powerstone token, the token copy won’t enter the battlefield tapped.")
        ruling("2022-10-14", "Powerstone tokens are a kind of predefined token. Each one has the artifact subtype “Powerstone” and the ability “{T}: Add {C}. This mana can’t be spent to cast a nonartifact spell.”")
        ruling("2022-10-14", "You can use the {C} added by a Powerstone token on anything that isn’t a nonartifact spell. This includes paying costs to activate abilities of both artifact and nonartifact permanents, paying ward costs, and so on.")
    }
}
