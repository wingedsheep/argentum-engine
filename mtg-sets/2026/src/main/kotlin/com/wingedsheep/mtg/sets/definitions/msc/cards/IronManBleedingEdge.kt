package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IronManBleedingEdge = card("Iron Man, Bleeding Edge") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 3
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever you cast an artifact spell, you may copy it, except the copy isn't legendary. Do this " +
        "only once each turn. (The copy becomes a token.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        effectOncePerTurn = true
        effect = Effects.May(Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, removeLegendary = true, mayChooseNewTargets = false))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "626"
        artist = "Ryan Pancoast"
        flavorText = "\"You haven't seen *anything* yet!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b14b6721-6491-41a4-afb4-93bd76f21173.jpg?1783903072"
    }
}
