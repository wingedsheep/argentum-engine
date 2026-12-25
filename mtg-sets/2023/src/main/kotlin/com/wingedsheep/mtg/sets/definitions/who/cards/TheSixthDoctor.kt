package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheSixthDoctor = card("The Sixth Doctor") {
    manaCost = "{4}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 3
    toughness = 3
    oracleText = "Time Lord's Prerogative — Whenever you cast a historic spell, copy it, except the copy isn't " +
        "legendary. This ability triggers only once each turn. (Artifacts, legendaries, and Sagas are " +
        "historic. A copy of a permanent spell becomes a token.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Historic)
        oncePerTurn = true
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, removeLegendary = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "159"
        artist = "Matt Stewart"
        flavorText = "\"This is a situation that requires tact and finesse. Fortunately, I am blessed with both!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c045ccb2-28d1-4bbe-9feb-3e86988fd24d.jpg?1783914622"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "Usually, a historic spell won't have any targets. However, if it does have one or more targets, those targets will remain the same for the copy. You won't get to choose new targets.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
    }
}
