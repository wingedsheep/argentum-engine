package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SlaughterhouseBouncer = card("Slaughterhouse Bouncer") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ogre Warrior"
    power = 3
    toughness = 3
    oracleText = "Hellbent — When this creature dies, if you have no cards in hand, target creature gets -3/-3 " +
        "until end of turn."

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.EmptyHand
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-3, -3, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Greg Staples"
        flavorText = "A Rakdos party is a flop if anyone lives to talk about it."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b70e71c1-5d95-44f3-99f1-b3b6eda8b26c.jpg?1783943426"
    }
}
