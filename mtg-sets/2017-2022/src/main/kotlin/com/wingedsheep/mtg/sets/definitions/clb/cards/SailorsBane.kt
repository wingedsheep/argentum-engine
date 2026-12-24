package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val SailorsBane = card("Sailors' Bane") {
    manaCost = "{7}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon Turtle"
    power = 7
    toughness = 7
    oracleText = "This spell costs {1} less to cast for each card you own in exile and in your graveyard that's an " +
        "instant card, a sorcery card, or a card that has an Adventure.\n" +
        "Ward {4} (Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "counter it unless that player pays {4}.)"

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmount.Add(DynamicAmounts.zone(Player.You, Zone.EXILE, GameObjectFilter.Instant or GameObjectFilter.Sorcery or GameObjectFilter.Any.withCardPredicate(CardPredicate.HasAdventure)).count(), DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Instant or GameObjectFilter.Sorcery or GameObjectFilter.Any.withCardPredicate(CardPredicate.HasAdventure)).count())))
        )
    }

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{4}")))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d175a716-5b69-401b-9902-684a30810288.jpg?1783922779"
    }
}
