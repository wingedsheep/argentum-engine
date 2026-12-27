package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val OodSphere = card("Ood Sphere") {
    colorIdentity = ""
    typeLine = "Plane — Horsehead Nebula"
    oracleText = "Song of the Ood — Noncreature spells have convoke. (A player's creatures can help cast those spells. Each creature they tap while casting a noncreature spell pays for {1} or one mana of that creature's color.)\nRed-Eye — Whenever chaos ensues, for each opponent, goad up to one target creature that opponent controls. Until your next turn, those creatures can't become tapped unless they're being declared as attackers."

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.CONVOKE, GameObjectFilter.Noncreature, player = Player.Each)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        targets(TargetFilter.CreatureOpponentControls, ownerDistribution = OwnerDistribution.UP_TO_ONE, distributeByController = true)
        val creature = EffectTarget.ContextTarget(0)
        effect = Effects.ForEachTarget(
            Effects.Goad(creature),
            Effects.GrantKeyword(AbilityFlag.CANT_TAP_EXCEPT_TO_ATTACK, creature, Duration.UntilYourNextTurn),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "594"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/642c9e68-4d5f-4e7f-894b-56dec4081fc7.jpg?1783914452"
        ruling("2023-10-13", "The creatures goaded by the Red-Eye ability can't be tapped by effects or tapped to pay any costs of abilities.")
    }
}
