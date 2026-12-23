package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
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
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val FirefluxSquad = card("Fireflux Squad") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 4
    toughness = 3
    oracleText = "Haste\n" +
        "Whenever this creature attacks, you may exile another target attacking creature you control. If " +
        "you do, reveal cards from the top of your library until you reveal a creature card. Put that card " +
        "onto the battlefield tapped and attacking and the rest on the bottom of your library in a random " +
        "order."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        optional = true
        val t = target(TargetFilter.CreatureYouControl.attacking().other())
        effect = Effects.IfYouDo(
            action = Effects.Pipeline {
                exile(gather(CardSource.Entity(t)), owner = Player.OwnerOf("target attacking creature", t))
            },
            then = Effects.Pipeline {
                val walk = gatherUntilMatch(GameObjectFilter.Creature)
                reveal(walk.revealed)
                move(
                    walk.match,
                    CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.TappedAndAttacking),
                    attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                )
                toLibraryBottom(exclude(walk.revealed, walk.match), order = CardOrder.Random)
            },
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bcff20b-06f7-4228-a99c-6ff46e73e353.jpg?1783931214"
        ruling("2020-04-17", "If you exile your entire library without exiling a creature card, you put the library back in a random order and continue. You won’t return the exiled attacking creature. Oops.")
        ruling("2020-04-17", "You choose which player or planeswalker the new creature is attacking. It doesn’t have to be attacking the same player or planeswalker that Fireflux Squad or the exiled creature was attacking.")
        ruling("2020-04-17", "Although the new creature is an attacking creature, it was never declared as an attacking creature. This means that abilities that trigger whenever a creature attacks won’t trigger when it enters the battlefield attacking.")
        ruling("2020-04-17", "Any effects that say that the new creature can’t attack (such as that of Propaganda, or if you get a creature with defender) affect only the declaration of attackers. They won’t stop the creature you find from entering the battlefield attacking.")
    }
}
