package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ghastlord of Fugue
 * {U/B}{U/B}{U/B}{U/B}{U/B}
 * Creature — Spirit Avatar
 * 4/4
 * This creature can't be blocked.
 * Whenever this creature deals combat damage to a player, that player reveals their hand.
 * You choose a card from it. That player exiles that card.
 *
 * The damaged player is [Player.TriggeringPlayer]; the reveal-and-choose-exile is the
 * [Patterns.Hand.revealHandAndExileChosen] shape with any card (lands included) choosable.
 */
val GhastlordOfFugue = card("Ghastlord of Fugue") {
    manaCost = "{U/B}{U/B}{U/B}{U/B}{U/B}"
    typeLine = "Creature — Spirit Avatar"
    power = 4
    toughness = 4
    oracleText = "This creature can't be blocked.\nWhenever this creature deals combat damage to a player, " +
        "that player reveals their hand. You choose a card from it. That player exiles that card."

    staticAbility { ability = CantBeBlocked() }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Patterns.Hand.revealHandAndExileChosen(
            target = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            filter = GameObjectFilter.Any,
            prompt = "Choose a card to exile"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Mike Dringenberg"
        flavorText = "\"He is a ghost that has never known life.\"\n—The Seer's Parables"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b118200-55e0-4d06-9e7e-ecde2814d24e.jpg?1783942732"
    }
}
