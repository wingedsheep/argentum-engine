package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinCadets = card("Goblin Cadets") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 1
    oracleText = "Whenever this creature blocks or becomes blocked, target opponent gains control of it. (This " +
        "removes this creature from combat.)"

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked()
        val t = target(Targets.Opponent)
        effect = Effects.GiveControl(permanent = EffectTarget.Self, newController = t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "189"
        artist = "Jerry Tiritilli"
        flavorText = "\"If you kids don't stop that racket, I'm turning this expedition around *right now!*\""
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60081115-16bc-4924-b76d-7cfc0ad2287c.jpg?1783946330"
    }
}
