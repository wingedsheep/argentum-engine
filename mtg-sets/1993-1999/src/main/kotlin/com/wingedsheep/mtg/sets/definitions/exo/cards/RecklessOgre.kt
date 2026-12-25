package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RecklessOgre = card("Reckless Ogre") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature attacks alone, it gets +3/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.Alone))
        effect = Effects.ModifyStats(3, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "98"
        artist = "Paolo Parente"
        flavorText = "There is no such thing as a regiment of ogres."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90d27b79-a22d-48d9-86b2-7ad02cab8697.jpg?1783946508"
    }
}
