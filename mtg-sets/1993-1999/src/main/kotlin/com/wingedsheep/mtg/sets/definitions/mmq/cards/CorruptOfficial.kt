package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CorruptOfficial = card("Corrupt Official") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Minion"
    power = 3
    toughness = 1
    oracleText = "{2}{B}: Regenerate this creature.\n" +
        "Whenever this creature becomes blocked, defending player discards a card at random."

    activatedAbility {
        cost = Costs.Mana("{2}{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Patterns.Hand.discardRandom(1, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "His favor comes at a high price."
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5cb652fc-5a21-4e02-a776-a38fb41ad18c.jpg?1783945954"
        ruling("2004-10-04", "It triggers only once even if blocked by more than one creature.")
    }
}
