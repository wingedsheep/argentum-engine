package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player

val ArchonOfValorsReach = card("Archon of Valor's Reach") {
    manaCost = "{4}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Archon"
    power = 5
    toughness = 6
    oracleText = "Flying, vigilance, trample\n" +
        "As this creature enters, choose artifact, enchantment, instant, sorcery, or planeswalker.\n" +
        "Players can't cast spells of the chosen type."

    keywords(Keyword.FLYING, Keyword.VIGILANCE, Keyword.TRAMPLE)

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.MODE,
            modeOptions = listOf("Artifact", "Enchantment", "Instant", "Sorcery", "Planeswalker").map { type ->
                ModeOption(id = type, label = type, description = "Players can't cast $type spells.")
            }
        )
    )

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each,
            spellFilter = GameObjectFilter.Any.ofChosenCardTypeComponent(ChoiceSlot.MODE)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c43f47e3-ebb8-4d6e-a00c-4c190e2d3daf.jpg?1783934853"
        ruling("2018-06-08", "Whether it’s legal to cast a spell is determined before its costs are paid. This means that if Archon of Valor’s Reach has sorcery as the chosen type, you can’t cast Morbid Curiosity, even if you wish to sacrifice Archon of Valor’s Reach to do so.")
        ruling("2018-06-08", "The enters-the-battlefield effect of Archon of Valor’s Reach is a replacement effect that doesn’t use the stack. No player can cast spells or activate abilities after it has entered the battlefield but before you choose a card type.")
    }
}
