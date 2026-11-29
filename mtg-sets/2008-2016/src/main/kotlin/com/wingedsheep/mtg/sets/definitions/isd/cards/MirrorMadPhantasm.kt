package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mirror-Mad Phantasm
 * {3}{U}{U}
 * Creature — Spirit
 * 5/1
 * Flying
 * {1}{U}: This creature's owner shuffles it into their library. If that player does, they reveal
 * cards from the top of that library until a card named Mirror-Mad Phantasm is revealed. The
 * player puts that card onto the battlefield and all other cards revealed this way into their
 * graveyard.
 *
 * "If that player does" is an [Effects.IfYouDo] over the self-shuffle: the `fromZone` guard makes
 * the shuffle a no-op once the Phantasm has left the battlefield, and the Auto criterion sees the
 * owner's library not grow, so nothing is revealed. Every later step names the *owner*
 * ([Player.OwnerOfSource]) — a stolen Phantasm digs through, and returns under, its owner's
 * control. The named card found may well be this same card.
 */
val MirrorMadPhantasm = card("Mirror-Mad Phantasm") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 5
    toughness = 1
    oracleText = "Flying\n{1}{U}: This creature's owner shuffles it into their library. If that player does, " +
        "they reveal cards from the top of that library until a card named Mirror-Mad Phantasm is revealed. " +
        "The player puts that card onto the battlefield and all other cards revealed this way into their graveyard."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        effect = Effects.IfYouDo(
            action = Effects.ShuffleIntoLibrary(EffectTarget.Self, fromZone = Zone.BATTLEFIELD),
            then = Effects.Pipeline {
                val owner = Player.OwnerOfSource
                val (found, revealed) = gatherUntilMatch(
                    GameObjectFilter.Any.named("Mirror-Mad Phantasm"),
                    player = owner
                )
                reveal(revealed, fromZone = Zone.LIBRARY, toZone = Zone.BATTLEFIELD)
                val rest = exclude(revealed, minus = found)
                move(found, CardDestination.ToZone(Zone.BATTLEFIELD, player = owner))
                move(rest, CardDestination.ToZone(Zone.GRAVEYARD, player = owner))
            }
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "68"
        artist = "Howard Lyon"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b20eea41-9daf-4ac1-8bad-bb4aa211bb53.jpg?1783940970"
        ruling("2011-09-22", "You can only activate the ability if you control Mirror-Mad Phantasm, even if you don't own it.")
        ruling("2011-09-22", "If no card named Mirror-Mad Phantasm is revealed (possibly because it was a card copying Mirror-Mad Phantasm or it was a token), all cards from that library will be put into their owner's graveyard.")
        ruling("2011-09-22", "If another creature (such as Necrotic Ooze) gains Mirror-Mad Phantasm's activated ability, its owner reveals cards until they reveal a card named Mirror-Mad Phantasm.")
    }
}
