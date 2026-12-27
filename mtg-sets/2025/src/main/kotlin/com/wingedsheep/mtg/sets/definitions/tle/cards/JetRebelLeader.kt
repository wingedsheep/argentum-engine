package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val JetRebelLeader = card("Jet, Rebel Leader") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Rebel Ally"
    power = 3
    toughness = 4
    oracleText = "Whenever Jet attacks, look at the top five cards of your library. You may put a creature card with " +
        "mana value 3 or less from among them onto the battlefield tapped and attacking. Put the rest on " +
        "the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(5, Player.You))
            val (picked, rest) = chooseUpToSplit(
                1, cards, filter = GameObjectFilter.Creature.manaValueAtMost(3),
                showAllCards = true,
                prompt = "You may put a creature onto the battlefield tapped and attacking"
            )
            move(picked, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.TappedAndAttacking),
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Keiuu"
        flavorText = "\"Gotta be quicker next time.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79d4b68c-36b9-4597-83f8-a869c5cf4b93.jpg?1783904834"
    }
}
