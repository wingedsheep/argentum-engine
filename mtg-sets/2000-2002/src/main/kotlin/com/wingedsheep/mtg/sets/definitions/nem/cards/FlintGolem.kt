package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlintGolem = card("Flint Golem") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature becomes blocked, defending player mills three cards."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Patterns.Library.mill(3, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Lou Harrison"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e62aa7e-d9f9-42d4-9eed-5f51f88047c6.jpg?1783945809"
    }
}
