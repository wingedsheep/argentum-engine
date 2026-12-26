package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Heartseeker = card("Heartseeker") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+1 and has \"{T}, Unattach Heartseeker: Destroy target creature.\"\n" +
        "Equip {5} ({5}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(2, 1, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Composite(Costs.Tap, Costs.UnattachGrantingPermanent)
            val t = target(TargetFilter.Creature)
            effect = Effects.Destroy(t)
        })
    }

    equipAbility("{5}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4f33c08-f3c3-4015-970d-ac0530f97c9c.jpg?1783944422"
        ruling("2004-12-01", "Heartseeker grants an ability to the equipped creature. The ability can target a creature with protection from artifacts (unless the equipped creature is an artifact creature).")
        ruling("2004-12-01", "The equipped creature’s controller chooses whether or not to activate the activated ability. It doesn’t matter who controls Heartseeker.")
        ruling("2004-12-01", "“Unattach Heartseeker” means just that — Heartseeker moves off the creature it was equipping and remains on the battlefield.")
    }
}
