package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoombotHarbinger = card("Doombot Harbinger") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Robot Villain"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature enters, you may mill four cards. (You may put the top four cards of your " +
        "library into your graveyard.)\n" +
        "When this creature dies, you may exile this card. When you do, return target creature card from " +
        "your graveyard to your hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        effect = Patterns.Library.mill(4)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReflexiveTrigger(
            action = Effects.Exile(EffectTarget.Self),
            optional = true,
        ) {
            val t = target(TargetFilter.CreatureInYourGraveyard)
            effect = Effects.ReturnToHandFromGraveyard(t)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "655"
        artist = "Myles Wohl"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/faa0c280-36e1-468b-8f88-61de394f250c.jpg?1783903062"
    }
}
