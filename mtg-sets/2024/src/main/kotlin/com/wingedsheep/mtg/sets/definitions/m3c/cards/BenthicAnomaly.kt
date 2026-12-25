package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val BenthicAnomaly = card("Benthic Anomaly") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Eldrazi Serpent"
    power = 7
    toughness = 8
    oracleText = "Devoid (This card has no color.)\n" +
        "When you cast this spell, for each opponent, choose a creature that player controls. Create a " +
        "token that's a copy of one of those creatures, except its power is equal to the total power of " +
        "those creatures, its toughness is equal to the total toughness of those creatures, and it's a " +
        "colorless Eldrazi creature."

    keywords(Keyword.DEVOID)

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Pipeline {
            val creatures = collectFrom(Player.EachOpponent) {
                val available = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature))
                chooseExactly(1, available, chooser = Chooser.SourceController, prompt = "Choose a creature for the copy")
            }
            val original = chooseExactly(1, creatures, prompt = "Choose which creature to copy")
            run(Effects.CreateTokenCopyOfTarget(
                target = original.asTarget,
                basePower = DynamicAmounts.powerSumOf(creatures),
                baseToughness = DynamicAmounts.toughnessSumOf(creatures),
                overrideColors = emptySet(),
                overrideSubtypes = setOf(Subtype.ELDRAZI),
                overrideCardTypes = setOf(CardType.CREATURE),
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Nino Is"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08ff764d-2c0d-4599-a22a-6a64766dad3a.jpg?1783911425"
        ruling("2024-06-07", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2024-06-07", "Devoid doesn't affect the color identity of the card for the purposes of the Commander variant. For example, while Abstruse Appropriation is colorless because it has devoid, its color identity is still white and black, and it can't be included in a Commander deck where the commander's color identity doesn't include both white and black.")
        ruling("2024-06-07", "Other cards and abilities can give a card with devoid a color. If that happens, it's just the new color, not that color and colorless.")
        ruling("2024-06-07", "If the copied creature is itself a token, the token created by Benthic Anomaly's ability copies the original characteristics of that token as stated by the effect that created it, with the listed exception.")
        ruling("2024-06-07", "Devoid works in all zones, not just on the battlefield.")
        ruling("2024-06-07", "If the copied creature is copying something else, then the token enters the battlefield as whatever that creature copied, with the listed exceptions.")
        ruling("2024-06-07", "A card with devoid is just colorless. It's not colorless and the colors of mana in its mana cost.")
        ruling("2024-06-07", "The token is an Eldrazi creature instead of its other types and subtypes and is colorless instead of retaining any of its colors. It retains any supertypes it had, such as legendary or snow. These are copiable values of the token that other effects may copy.")
        ruling("2024-06-07", "The token copies exactly what was printed on the original card and nothing else, with the listed exceptions (unless that creature is itself copying something else; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2024-06-07", "If a card loses devoid, it will still be colorless. This is because effects that change an object's color (like the one created by devoid) are considered before the object loses devoid.")
        ruling("2024-06-07", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the creature will also work.")
        ruling("2024-06-07", "Benthic Anomaly's triggered ability will resolve before Benthic Anomaly does. If Benthic Anomaly is countered or otherwise leaves the stack in response to that triggered ability, the triggered ability will still resolve as normal.")
    }
}
