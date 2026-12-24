package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val Rumbleweed = card("Rumbleweed") {
    manaCost = "{10}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant Elemental"
    power = 8
    toughness = 8
    oracleText = "This spell costs {1} less to cast for each land card in your graveyard.\n" +
        "Reach, vigilance, trample\n" +
        "When this creature enters, other creatures you control get +3/+3 and gain trample until end of turn."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Land)))
        )
    }

    keywords(Keyword.REACH, Keyword.VIGILANCE, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.modifyStatsForAll(3, 3, GroupFilter.OtherCreaturesYouControl) then
            Patterns.Group.grantKeywordToAll(Keyword.TRAMPLE, GroupFilter.OtherCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Filip Burburan"
        flavorText = "It's a one-ecosystem army."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe1ecd63-075b-4eda-a9f7-d7f282c81d3b.jpg?1783911962"
        ruling("2024-04-12", "Rumbleweed’s first ability doesn’t change its mana value, which is always 11.")
        ruling("2024-04-12", "Rumbleweed’s last ability affects only creatures you control at the time it resolves. Creatures you begin to control later in the turn and noncreature permanents that become creatures later in the turn won’t get +3/+3 or gain trample.")
    }
}
