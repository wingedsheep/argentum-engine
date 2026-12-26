package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Possessed Nomad — Torment #13
 * {2}{W}{W} · Creature — Human Nomad Horror · 3/3
 *
 * Vigilance
 * Threshold — As long as there are seven or more cards in your graveyard, this creature gets +1/+1, is
 * black, and has "{2}{B}, {T}: Destroy target white creature."
 *
 * Black replaces white (CR 105.3). The three parts are one effect that begins with the color, so the
 * +1/+1 goes on even if this creature loses its abilities (CR 613.6).
 */
val PossessedNomad = card("Possessed Nomad") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Nomad Horror"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +1/+1, " +
        "is black, and has \"{2}{B}, {T}: Destroy target white creature.\""

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = CompositeStaticAbility(
                listOf(
                    ModifyStats(powerBonus = 1, toughnessBonus = 1, filter = GroupFilter.source()),
                    SetColors(setOf(Color.BLACK), GroupFilter.source()),
                    GrantStaticAbility(
                        ability = GrantActivatedAbility(
                            ability = grantedActivatedAbility {
                                cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Tap)
                                val creature = target(TargetFilter.Creature.withColor(Color.WHITE))
                                effect = Effects.Destroy(creature)
                                description = "{2}{B}, {T}: Destroy target white creature."
                            },
                            filter = GroupFilter.source(),
                        ),
                        filter = GroupFilter.source(),
                    ),
                )
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d9dfae5-63f6-401a-9dec-afe838190824.jpg?1783945168"
    }
}
