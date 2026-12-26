package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VodalianMystic = card("Vodalian Mystic") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}: Target instant or sorcery spell becomes the color of your choice."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.ChooseColorThen(Effects.ChangeColorToChosen(t, Duration.Permanent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Bob Petillo"
        flavorText = "\"Sometimes when I look at the ocean, I could swear it changes colors.\"\n—Sisay"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81ec203a-067e-4360-9b4d-2d67db472aab.jpg?1783945350"
        ruling("2004-10-04", "It can target spells of type instant or sorcery, and not spells of other types that say they can be cast “any time you could cast” an instant or sorcery.")
    }
}
