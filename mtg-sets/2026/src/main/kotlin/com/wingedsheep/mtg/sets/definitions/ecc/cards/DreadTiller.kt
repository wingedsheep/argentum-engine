package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DreadTiller = card("Dread Tiller") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Artifact Creature — Scarecrow"
    power = 2
    toughness = 4
    oracleText = "When this creature enters, put a -1/-1 counter on target creature.\n" +
        "Whenever a creature with a -1/-1 counter on it dies, you may put a land card from your hand or " +
        "graveyard onto the battlefield tapped."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withCounter(CounterType.MINUS_ONE_MINUS_ONE)).dies()
        effect = Effects.Pipeline {
            val lands = gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), filter = GameObjectFilter.Land))
            val land = chooseUpTo(1, lands, prompt = "Put a land onto the battlefield tapped?")
            move(land, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Steven Belledin"
        flavorText = "\"I told you not to build it with blighted wood.\"\n—Lysh, kithkin wickersmith"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e2692eb-5a01-4b62-9d4d-263a553975ab.jpg?1783904601"
    }
}
