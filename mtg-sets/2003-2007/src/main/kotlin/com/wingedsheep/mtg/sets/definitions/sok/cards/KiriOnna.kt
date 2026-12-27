package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KiriOnna = card("Kiri-Onna") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, return target creature to its owner's hand.\n" +
        "Whenever you cast a Spirit or Arcane spell, you may return this creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.ReturnToHand(t)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.ReturnToHand(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "Kensuke Okabayashi"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dafb963c-18a5-4770-afb9-0121c614de40.jpg?1783944164"
        ruling("2005-06-01", "If there are no other creatures on the battlefield as Kiri-Onna enters, you must target Kiri-Onna with its own ability.")
    }
}
