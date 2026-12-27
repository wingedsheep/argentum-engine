package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val ThrastaTempestsRoar = card("Thrasta, Tempest's Roar") {
    manaCost = "{10}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Dinosaur"
    power = 7
    toughness = 7
    oracleText = "This spell costs {3} less to cast for each other spell cast this turn.\n" +
        "Trample, haste\n" +
        "Trample over planeswalkers (This creature can deal excess combat damage to the controller of the planeswalker it's attacking.)\n" +
        "Thrasta has hexproof as long as it entered this turn."

    keywords(Keyword.TRAMPLE, Keyword.HASTE, Keyword.TRAMPLE_OVER_PLANESWALKERS)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(
                DynamicAmounts.spellsCastThisTurn(Player.Each) * 3
            ))
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HEXPROOF, GroupFilter.source())
        condition = Conditions.SourceMatches(GameObjectFilter.Permanent.enteredThisTurn())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "178"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/6172da14-9a87-4cf9-aff5-aca3470a67ef.jpg?1783926824"
        ruling("2021-06-18", "Trample and trample over planeswalkers can both apply during the same combat. For example, if Thrasta is attacking a planeswalker with two loyalty counters on it and is blocked by a 3/3 creature, you could have Thrasta assign 3 combat damage to the blocking creature, 2 combat damage to the planeswalker, and 2 combat damage to the defending player.")
        ruling("2021-06-18", "In some rare, strange cases, a planeswalker that is also a creature may block Thrasta while Thrasta is attacking that same planeswalker. (I did say strange.) Assuming no other creatures are blocking Thrasta and the blocking creature has no damage marked on it, Thrasta's controller must assign at least as much damage to that creature planeswalker equal to its toughness or the number of loyalty counters it has, whichever is greater.")
        ruling("2021-06-18", "If a planeswalker that is being attacked by Thrasta is somehow also a creature, Thrasta still deals excess damage based on that planeswalker's loyalty, not its toughness.")
        ruling("2021-06-18", "Trample over planeswalkers takes into account any other damage being assigned to the planeswalker at the same time. For example, if Thrasta and a 2/2 Bear Cub are attacking a planeswalker with seven loyalty counters on it (and are unblocked), Thrasta can assign 5 damage to the defending planeswalker and 2 damage to the defending player.")
        ruling("2021-06-18", "Trample over planeswalkers means that when Thrasta, Tempest's Roar deals combat damage to a planeswalker it's attacking, it can assign any amount of excess damage to that planeswalker's controller. Excess damage to a planeswalker is damage greater than the number of loyalty counters that planeswalker has. Deathtouch does not cause damage dealt to a planeswalker to be lethal.")
    }
}
