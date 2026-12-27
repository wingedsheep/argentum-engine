package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MichelangeloOnTheScene = card("Michelangelo, On the Scene") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Ninja Turtle"
    power = 2
    toughness = 2
    oracleText = "Trample (This creature can deal excess combat damage to the player it's attacking.)\n" +
        "Michelangelo enters with a +1/+1 counter on him for each land you control.\n" +
        "When Michelangelo dies, return this card to your hand."

    keywords(Keyword.TRAMPLE)

    replacementEffect(EntersWithDynamicCounters(
        count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count()
    ))

    triggeredAbility {
        trigger = Triggers.self.dies()
        triggerZone = Zone.GRAVEYARD
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "124"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60a80d88-1f76-4a97-9e61-3a0d6304c9c2.jpg?1783904134"
    }
}
