package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFourthDoctor = card("The Fourth Doctor") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 4
    toughness = 4
    oracleText = "You may look at the top card of your library any time.\n" +
        "Would You Like A...? — Once each turn, you may play a historic land or cast a historic spell from " +
        "the top of your library. When you do, create a Food token. (Artifacts, legendaries, and Sagas are " +
        "historic.)"

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    staticAbility {
        ability = PlayLandsAndCastFilteredFromTopOfLibrary(
            spellFilter = GameObjectFilter.Historic,
            landFilter = GameObjectFilter.Land and GameObjectFilter.Historic
        )
        condition = Conditions.All(
            Conditions.Not(Conditions.YouPlayedLandThisTurn(fromZone = Zone.LIBRARY)),
            Conditions.CompareAmounts(DynamicAmounts.spellsCastThisTurn(filter = GameObjectFilter.Historic, fromZone = Zone.LIBRARY), ComparisonOperator.EQ, 0)
        )
    }

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.casts(GameObjectFilter.Historic, requires = setOf(SpellCastPredicate.CastFromZone(Zone.LIBRARY))),
            Triggers.you.playsLandFrom(Zone.LIBRARY)
        )
        triggerRestriction = Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Historic)
        oncePerTurn = true
        effect = Effects.CreateFood()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "David Auden Nash"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c84ea0fd-efc7-4614-9f8f-41a3c71fceaa.jpg?1783914689"
        ruling("2023-10-13", "If the top card of your library changes during the process of casting a spell or activating an ability, you can't look at the new top card until the process of casting the spell or activating the ability ends (all targets are chosen, all costs are paid, and so on).")
        ruling("2023-10-13", "Essentially, The Fourth Doctor lets you play with the top card of your library revealed only to you. Knowing what that card is becomes part of the information you have access to, just like you can look at the cards in your hand. You may look at the top card of your library whenever you want, even if you don't have priority. This action doesn't use the stack.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
    }
}
