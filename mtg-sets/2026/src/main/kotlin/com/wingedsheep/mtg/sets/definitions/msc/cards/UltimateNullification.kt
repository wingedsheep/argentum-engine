package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UltimateNullification = card("Ultimate Nullification") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a legendary creature.\n" +
        "Exile all creatures and graveyards. Put Ultimate Nullification on the bottom of its owner's library."

    additionalCost(Costs.additional.SacrificePermanent(filter = GameObjectFilter.Creature.legendary()))

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.Exile(EffectTarget.IterationEntity)) then
            Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
                val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD))
                exile(graveyard)
            })
        selfPutOnBottomOfLibrary()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Erikas Perl"
        flavorText = "The Ultimate Nullifier, the one weapon Galactus fears, holds the means to lay waste to a universe."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c27ca1c-8f2d-4ac8-aef1-bb6201763392.jpg?1783903294"
    }
}
