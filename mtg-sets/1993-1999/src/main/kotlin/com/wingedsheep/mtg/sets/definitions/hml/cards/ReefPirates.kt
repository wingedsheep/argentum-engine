package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReefPirates = card("Reef Pirates") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Zombie Pirate"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals damage to an opponent, that player mills a card."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        effect = Patterns.Library.mill(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36a"
        artist = "Tom Wänerstrand"
        flavorText = "\"Corpses for crew don't sit well with me. Zeki and his dead ship had best keep their distance.\"\n—Joskun, An-Havva Constable"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b742d75-860d-4b90-89cb-4292f18aed39.jpg?1783947294"
    }
}
