package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val BanishToAnotherUniverse = card("Banish to Another Universe") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Affinity for historic permanents (This spell costs {1} less to cast for each artifact, legendary, " +
        "and/or Saga permanent you control.)\n" +
        "When this enchantment enters, exile target nonland permanent an opponent controls until this " +
        "enchantment leaves the battlefield."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent and GameObjectFilter.Historic).count()))
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.NonlandPermanent.opponentControls())
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "David Astruga"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61f39d4c-af2d-486d-9408-b987474f8352.jpg?1783914683"
        ruling("2023-10-13", "If Banish to another Universe leaves the battlefield before its triggered ability resolves, the target permanent will not be exiled.")
    }
}
