package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Fecundity = card("Fecundity") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature dies, that creature's controller may draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        effect = Effects.May(
            Effects.DrawCards(1, EffectTarget.ControllerOfTriggeringEntity),
            decisionMaker = EffectTarget.ControllerOfTriggeringEntity
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "251"
        artist = "Rebecca Guay"
        flavorText = "Life is eternal. A lifetime is ephemeral."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54c93c11-448c-402d-ac55-8d5ab4c83d7b.jpg?1783946316"
        ruling("2018-12-07", "In a multiplayer game, if a player loses the game, triggered abilities that player controls are removed from the stack and no more from that player can be added. This means that if a creature an opponent controls dies while you control Fecundity, and you lose the game before Fecundity’s triggered ability resolves (perhaps because you lost the game at the same time that the creature died), that player won’t draw a card.")
    }
}
