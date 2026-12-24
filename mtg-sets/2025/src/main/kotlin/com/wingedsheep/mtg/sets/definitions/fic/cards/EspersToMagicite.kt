package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.inCollection
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val EspersToMagicite = card("Espers to Magicite") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Exile each opponent's graveyard. When you do, choose up to one target creature card exiled this " +
        "way. Create a token that's a copy of that card, except it's an artifact and it loses all other " +
        "card types."

    spell {
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, Player.EachOpponent)
            val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
            ifNotEmpty(exiled) {
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    val creature = target(TargetFilter(GameObjectFilter.Creature.inCollection(exiled), Zone.EXILE), optional = true)
                    effect = Effects.CreateTokenCopyOfTarget(
                        creature, overrideCardTypes = setOf(CardType.ARTIFACT), overrideSubtypes = emptySet()
                    )
                })
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "AKAGI"
        flavorText = "\"Come to me, my magicite pretty . . . come, and help me build the Magitek Empire of Kefka!\""
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cb18871-dd23-4ce8-a535-16adefae63c0.jpg?1783906359"
        ruling("2025-06-06", "If the copied card has {X} in its mana cost, X is 0.")
        ruling("2025-06-06", "You don't choose a target for Espers to Magicite at the time you cast it. Rather, a second \"reflexive\" ability triggers when you exile each opponent's graveyard this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
        ruling("2025-06-06", "If a card copied by the token had any \"when [this permanent] enters\" abilities, the token also has those abilities, and they'll trigger when it's created. Similarly, any \"as [this permanent] enters\" or \"[this permanent] enters with\" abilities that the token has copied will also work.")
        ruling("2025-06-06", "The token is an artifact instead of its other types. This is a copiable value of the token that other effects may copy.")
        ruling("2025-06-06", "Except for the listed exceptions, the token copies exactly what was printed on the original card and nothing else. It doesn't copy any information about the object the card may have been at any point before it was exiled.")
    }
}
