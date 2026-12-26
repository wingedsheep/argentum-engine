package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LeoninBola = card("Leonin Bola") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has \"{T}, Unattach Leonin Bola: Tap target creature.\"\n" +
        "Equip {1} ({1}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Composite(Costs.Tap, Costs.UnattachGrantingPermanent)
            val t = target(TargetFilter.Creature)
            effect = Effects.Tap(t)
        })
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7eab112-20a6-414f-84c9-678580485420.jpg?1783944422"
        ruling("2004-12-01", "Leonin Bola grants an ability to the equipped creature. The ability can target a creature with protection from artifacts (unless the equipped creature is an artifact creature).")
        ruling("2004-12-01", "The equipped creature’s controller chooses whether or not to activate the activated ability. It doesn’t matter who controls Leonin Bola.")
        ruling("2004-12-01", "“Unattach Leonin Bola” means just that — Leonin Bola moves off the creature it was equipping and remains on the battlefield.")
    }
}
