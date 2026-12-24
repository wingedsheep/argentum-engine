package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val BasandraBattleSeraph = card("Basandra, Battle Seraph") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Players can't cast spells during combat.\n" +
        "{R}: Target creature attacks this turn if able."

    keywords(Keyword.FLYING)
    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each,
            condition = Conditions.IsInStep(
                Step.BEGIN_COMBAT, Step.DECLARE_ATTACKERS, Step.DECLARE_BLOCKERS,
                Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE, Step.END_COMBAT,
                yoursOnly = false
            )
        )
    }
    activatedAbility {
        cost = Costs.Mana("{R}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.MarkMustAttackThisTurn(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "184"
        artist = "Terese Nielsen"
        flavorText = "\"Why listen to the mumblings of wizards when the lash speaks true?\""
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df9359aa-1ffd-4451-a154-bd46622f60b9.jpg?1783941185"
        ruling("2011-09-22", "If, during a player’s declare attackers step, a creature is tapped, is affected by a spell or ability that says it can’t attack, or hasn’t been under that player’s control continuously since the turn began (and doesn’t have haste), then it doesn’t attack. If there’s a cost associated with having a creature attack, the player isn’t forced to pay that cost, so it doesn’t have to attack in that case either.")
        ruling("2011-09-22", "While Basandra, Battle Seraph is on the battlefield, players can’t cast any spells during the combat phase, including permanent spells with flash.")
        ruling("2011-09-22", "Players may still activate abilities during combat.")
    }
}
