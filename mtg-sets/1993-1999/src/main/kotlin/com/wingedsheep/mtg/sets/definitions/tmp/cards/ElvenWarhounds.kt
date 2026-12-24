package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ElvenWarhounds = card("Elven Warhounds") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dog"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature becomes blocked by a creature, put that creature on top of its owner's " +
        "library."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.PutOnTopOfLibrary(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "225"
        artist = "Kev Walker"
        flavorText = "\"If a creature is dumb enough to love you for leashing it, why would you want to follow its lead?\"\n—Mirri of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29138c1e-11cb-488f-8e04-f5488e08a81e.jpg?1783946619"
    }
}
