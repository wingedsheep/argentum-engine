package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JaniceRandEssentialAide = card("Janice Rand, Essential Aide") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Advisor"
    power = 3
    toughness = 3
    oracleText = "Whenever a commander you control enters or attacks, put a +1/+1 counter on it, then reveal cards " +
        "from the top of your library until you reveal a land card. Put that card onto the battlefield " +
        "tapped and the rest on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.a(GameObjectFilter.Permanent.youControl().commander()).enters(),
            Triggers.a(GameObjectFilter.Creature.youControl().commander()).attacks()
        )
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity) then Effects.Pipeline {
            val (land, seen) = gatherUntilMatch(GameObjectFilter.Land)
            reveal(seen)
            move(land, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
            toLibraryBottom(exclude(seen, land), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Ana Teresa Rivera"
        flavorText = "The ever-resourceful Yeoman Rand approached scheduling conflicts and firefights with equal poise."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92925156-ffd3-4f8a-8592-ccbd935ab894.jpg?1793281231"
        ruling("2026-10-07", "Janice Rand's ability considers any commander you control, not only your commander.")
    }
}
