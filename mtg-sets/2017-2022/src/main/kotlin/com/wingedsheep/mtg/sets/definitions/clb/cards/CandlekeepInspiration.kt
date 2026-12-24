package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val CandlekeepInspiration = card("Candlekeep Inspiration") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, creatures you control have base power and toughness X/X, where X is the number " +
        "of cards you own in exile and in your graveyard that are instant cards, are sorcery cards, and/or " +
        "have an Adventure."

    val size = DynamicAmount.Add(DynamicAmounts.zone(Player.You, Zone.EXILE, GameObjectFilter.Instant or GameObjectFilter.Sorcery or GameObjectFilter.Any.withCardPredicate(CardPredicate.HasAdventure)).count(), DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Instant or GameObjectFilter.Sorcery or GameObjectFilter.Any.withCardPredicate(CardPredicate.HasAdventure)).count())

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.SetBasePowerAndToughness(size, size, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Leonardo Santanna"
        flavorText = "Tales of heroes past galvanize the heroes of the future."
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33464767-45f3-42b8-8d83-33b090eead93.jpg?1783922794"
        ruling("2022-06-10", "The value of X is locked in at the time that Candlekeep Inspiration resolves. The power and toughness of creatures affected by it will not change as cards enter and leave exile and/or your graveyard.")
        ruling("2022-06-10", "The set of creatures that Candlekeep Inspiration applies to is locked in as it resolves. Creatures that enter the battlefield under your control after it resolves will not be affected.")
    }
}
