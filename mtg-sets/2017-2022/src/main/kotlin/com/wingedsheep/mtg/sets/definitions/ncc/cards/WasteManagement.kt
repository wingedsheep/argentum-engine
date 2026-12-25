package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val WasteManagement = card("Waste Management") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Kicker {3}{B} (You may pay an additional {3}{B} as you cast this spell.)\n" +
        "Exile up to two target cards from a single graveyard. If this spell was kicked, instead exile " +
        "target player's graveyard. Create a 2/2 black Rogue creature token for each creature card exiled " +
        "this way."

    keywordAbility(KeywordAbility.kicker("{3}{B}"))

    spell {
        target = TargetObject(
            filter = TargetFilter.CardInGraveyard, count = 2, minCount = 0, sameOwner = true
        )
        effect = Effects.Pipeline {
            val cards = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
            val creatures = filter(exiled, GameObjectFilter.Creature)
            run(Effects.CreateToken(
                power = 2, toughness = 2, count = creatures.count,
                colors = setOf(Color.BLACK), creatureTypes = setOf("Rogue"),
                imageUri = "https://cards.scryfall.io/normal/front/0/6/06e503b9-a822-4c42-b478-1f598bc5941d.jpg?1783922961"
            ))
        }
        val player = kickerTarget(Targets.Player)
        kickerEffect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, player.asPlayer)
            val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
            val creatures = filter(exiled, GameObjectFilter.Creature)
            run(Effects.CreateToken(
                power = 2, toughness = 2, count = creatures.count,
                colors = setOf(Color.BLACK), creatureTypes = setOf("Rogue"),
                imageUri = "https://cards.scryfall.io/normal/front/0/6/06e503b9-a822-4c42-b478-1f598bc5941d.jpg?1783922961"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Aaron Miller"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f979e7a-4e7b-4b7b-b4eb-cefa3c02d64f.jpg?1783923365"
        ruling("2022-04-29", "Waste Management's controller will create a 2/2 black Rogue creature token for each creature card exiled this way whether it was kicked or not.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
