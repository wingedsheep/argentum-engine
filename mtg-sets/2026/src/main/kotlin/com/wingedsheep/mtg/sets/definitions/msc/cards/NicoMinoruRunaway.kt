package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NicoMinoruRunaway = card("Nico Minoru, Runaway") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Warlock Hero"
    power = 2
    toughness = 4
    oracleText = "Whenever you cast a spell from anywhere other than your hand, Nico Minoru deals 2 damage to each " +
        "opponent.\n" +
        "{2}{R}, {T}, Discard a card: Exile cards from the top of your library until you exile a nonland " +
        "card. You may cast that card without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.Pipeline {
            val (hit, seen) = gatherUntilMatch(GameObjectFilter.Nonland)
            exile(seen)
            castOneForFree(hit)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "700"
        artist = "Carissa Susilo"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89c21b09-8869-4d94-bf29-29c8d1c69d4f.jpg?1783903048"
    }
}
