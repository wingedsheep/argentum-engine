package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedByCreaturesWithLessPower
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Aura Gnarlid — Rise of the Eldrazi #175 (canonical printing)
 * {2}{G} · Creature — Beast · 2/2
 *
 * Wandering Wolf's attacker-side [CantBeBlockedByCreaturesWithLessPower] (compared on projected
 * power as blockers are declared) plus a self [GrantDynamicStats] counting every Aura on the
 * battlefield, whoever controls it.
 */
val AuraGnarlid = card("Aura Gnarlid") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "Creatures with power less than this creature's power can't block it.\n" +
        "This creature gets +1/+1 for each Aura on the battlefield."

    staticAbility {
        ability = CantBeBlockedByCreaturesWithLessPower()
    }

    staticAbility {
        val auras = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Any.withSubtype(Subtype.AURA)).count()
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = auras,
            toughnessBonus = auras
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "175"
        artist = "Lars Grant-West"
        flavorText = "Kill a gnarlid with your first blow, or it'll cheerfully show you how it's done."
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f8dbb4f-4b01-4666-b62f-a2323dac7a19.jpg?1783941968"
        ruling(
            "2010-06-15",
            "The power of each potential blocking creature is checked against Aura Gnarlid's power only as " +
                "blockers are declared. Once a creature blocks Aura Gnarlid, increasing the Gnarlid's power or " +
                "decreasing the blocking creature's power won't undo that block."
        )
        ruling("2010-06-15", "Aura Gnarlid's second ability counts each Aura regardless of who controls it.")
    }
}
