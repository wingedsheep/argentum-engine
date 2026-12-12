package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Riptide Pilferer — Planar Chaos #60
 * {1}{U} · Creature — Merfolk Rogue · 1/1
 *
 * Whenever this creature deals combat damage to a player, that player discards a card.
 * Morph {U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)
 */
val RiptidePilferer = card("Riptide Pilferer") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a player, that player discards a card.\n" +
        "Morph {U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Patterns.Hand.discardCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        description = "Whenever this creature deals combat damage to a player, that player discards a card."
    }

    morph = "{U}"

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bcc3c1a-edb5-4534-aafa-5e078d503e64.jpg?1783943157"
    }
}
