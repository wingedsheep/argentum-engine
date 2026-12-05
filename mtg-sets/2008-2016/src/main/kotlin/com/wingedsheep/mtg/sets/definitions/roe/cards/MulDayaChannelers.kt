package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.RevealTopOfLibrary
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mul Daya Channelers — Rise of the Eldrazi #198 (canonical printing)
 * {1}{G}{G} · Creature — Elf Druid Shaman · 2/2
 *
 * The two "as long as" clauses are independent conditions on the revealed top card, so a
 * creature land on top (Dryad Arbor) grants both bonuses (2010-06-15 ruling). The mana ability
 * is *granted* while a land is on top, not a printed ability with an activation restriction.
 */
val MulDayaChannelers = card("Mul Daya Channelers") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid Shaman"
    power = 2
    toughness = 2
    oracleText = "Play with the top card of your library revealed.\n" +
        "As long as the top card of your library is a creature card, this creature gets +3/+3.\n" +
        "As long as the top card of your library is a land card, this creature has \"{T}: Add two mana of any one color.\""

    staticAbility { ability = RevealTopOfLibrary }

    staticAbility {
        condition = Conditions.EntityMatches(EffectTarget.LibraryTop(), GameObjectFilter.Creature)
        ability = ModifyStats(powerBonus = 3, toughnessBonus = 3, filter = GroupFilter.source())
    }

    staticAbility {
        condition = Conditions.EntityMatches(EffectTarget.LibraryTop(), GameObjectFilter.Land)
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                effect = Effects.AddAnyColorMana(2)
                manaAbility = true
            },
            filter = GroupFilter.source(),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "198"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d362c3b-f9e1-476b-b5fd-d1292bbc257c.jpg?1783941961"
        ruling("2013-04-15", "The top card of your library isn't in your hand, so you can't suspend it, cycle it, discard it, or activate any of its activated abilities.")
        ruling("2013-04-15", "If the top card of your library changes while you're casting a spell, playing a land, or activating an ability, the new top card won't be revealed until you finish doing so.")
        ruling("2013-04-15", "When playing with the top card of your library revealed, if an effect tells you to draw several cards, reveal each one before you draw it.")
        ruling("2010-06-15", "If the top card of your library is both a creature card and a land card (as Dryad Arbor is), Mul Daya Channelers gets both bonuses.")
    }
}
