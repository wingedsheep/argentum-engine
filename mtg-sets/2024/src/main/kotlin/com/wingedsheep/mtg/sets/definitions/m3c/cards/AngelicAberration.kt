package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val AngelicAberration = card("Angelic Aberration") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Eldrazi Angel"
    power = 4
    toughness = 4
    oracleText = "Devoid (This card has no color.)\n" +
        "Flying, vigilance\n" +
        "When this creature enters, sacrifice any number of creatures each with base power or toughness 1 " +
        "or less. Create that many 4/4 colorless Eldrazi Angel creature tokens with flying and vigilance."

    keywords(Keyword.DEVOID, Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.SacrificeAnyNumber(GameObjectFilter.Creature.basePowerOrToughnessAtMost(1)) then
            Effects.CreateToken(
                count = DynamicAmounts.permanentsSacrificedThisWay(),
                power = 4, toughness = 4,
                creatureTypes = setOf("Eldrazi", "Angel"),
                keywords = setOf(Keyword.FLYING, Keyword.VIGILANCE),
                imageUri = "https://cards.scryfall.io/normal/front/c/1/c1ce831f-3e80-4205-884f-a912b5d53742.jpg?1783911128"
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c79a5bbe-7b70-4b05-a336-9b2bcb2f2b8f.jpg?1783911427"
        ruling("2024-06-07", "Normally, a creature's base power and toughness are the power and toughness printed on the card or, for a token, the power and toughness set by the effect that created it. If another effect sets a creature's power and toughness to specific numbers or values, those become its base power and toughness. If an effect modifies a creature's power and/or toughness without setting them, that is not included when determining its base power and toughness.")
        ruling("2024-06-07", "Devoid doesn't affect the color identity of the card for the purposes of the Commander variant. For example, while Abstruse Appropriation is colorless because it has devoid, its color identity is still white and black, and it can't be included in a Commander deck where the commander's color identity doesn't include both white and black.")
        ruling("2024-06-07", "Some creatures have base power and toughness 0/0 and an ability that gives them a bonus based on some criteria. Those are not characteristic-defining abilities, and that ability doesn't change its base power and toughness.")
        ruling("2024-06-07", "If a card loses devoid, it will still be colorless. This is because effects that change an object's color (like the one created by devoid) are considered before the object loses devoid.")
        ruling("2024-06-07", "Devoid works in all zones, not just on the battlefield.")
        ruling("2024-06-07", "A card with devoid is just colorless. It's not colorless and the colors of mana in its mana cost.")
        ruling("2024-06-07", "Other cards and abilities can give a card with devoid a color. If that happens, it's just the new color, not that color and colorless.")
        ruling("2024-06-07", "If a creature has a characteristic-defining ability that sets its power and toughness, indicated with a */* or similar in the power and toughness box, that ability is taken into account when determining its base power and toughness.")
    }
}
