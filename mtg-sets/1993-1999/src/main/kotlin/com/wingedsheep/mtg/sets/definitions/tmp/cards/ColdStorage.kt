package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ColdStorage = card("Cold Storage") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}: Exile target creature you control.\n" +
        "Sacrifice this artifact: Return each creature card exiled with this artifact to the battlefield " +
        "under your control."

    activatedAbility {
        cost = Costs.Mana("{3}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ExileLinkedToSource(t)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromLinkedExile())
            val creatures = filter(cards, GameObjectFilter.Creature)
            move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "280"
        artist = "Greg Simanson"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b26e28d4-50e1-41db-984d-c55781295012.jpg?1783946606"
        ruling("2008-04-01", "For a time, the second ability returned all cards exiled by it to the battlefield, regardless of what types they had while exiled. It has been restored to its original functionality, so only cards that actually have the type Creature will get returned.")
        ruling("2004-10-04", "If this card leaves the battlefield, the cards it exiled remain exiled.")
        ruling("2004-10-04", "If it exiles a token creature, the token ceases to exist and will not return.")
    }
}
