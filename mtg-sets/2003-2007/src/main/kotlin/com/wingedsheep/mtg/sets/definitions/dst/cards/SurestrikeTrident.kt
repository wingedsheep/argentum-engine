package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword

val SurestrikeTrident = card("Surestrike Trident") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has first strike and \"{T}, Unattach Surestrike Trident: This creature deals " +
        "damage equal to its power to target player or planeswalker.\"\n" +
        "Equip {4} ({4}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Composite(Costs.Tap, Costs.UnattachGrantingPermanent)
            val t = target(Targets.PlayerOrPlaneswalker)
            effect = Effects.DealDamage(DynamicAmounts.sourcePower(), t)
        })
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfcb621d-5831-4b7c-b3e1-c321a6e10392.jpg?1783944417"
        ruling("2004-12-01", "Surestrike Trident grants an ability to the equipped creature.")
        ruling("2004-12-01", "The equipped creature’s controller chooses whether or not to activate the activated ability. It doesn’t matter who controls Surestrike Trident.")
        ruling("2004-12-01", "“Unattach Surestrike Trident” means just that — Surestrike Trident moves off the creature it was equipping and remains on the battlefield.")
    }
}
