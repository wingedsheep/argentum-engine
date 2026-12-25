package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedLoyaltyAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ElspethsTalent = card("Elspeth's Talent") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant planeswalker\n" +
        "Enchanted planeswalker has \"[+1]: Create three 1/1 white Soldier creature tokens.\"\n" +
        "Whenever you activate a loyalty ability of enchanted planeswalker, creatures you control get " +
        "+2/+2 and gain vigilance until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Planeswalker)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedLoyaltyAbility(1) {
                effect = Effects.CreateToken(
                    power = 1, toughness = 1, count = 3,
                    creatureTypes = setOf("Soldier"),
                    colors = setOf(Color.WHITE),
                    imageUri = "https://cards.scryfall.io/normal/front/d/0/d0cc09a9-a21b-40ee-8b68-bc084f71737d.jpg?1783916653"
                )
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    triggeredAbility {
        trigger = Triggers.you.activatesAbility(of = GameObjectFilter.Planeswalker.attachedToBySource(), loyalty = true)
        effect = Patterns.Group.modifyStatsForAll(2, 2, GroupFilter.AllCreaturesYouControl) then
            Patterns.Group.grantKeywordToAll(Keyword.VIGILANCE, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Jeremy Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52b20ab7-2a35-479b-bdc4-88ecde5d496c.jpg?1783917250"
        ruling("2023-04-14", "You can activate one loyalty ability of each planeswalker you control during each of your turns, whether that ability is one it always has or the one it gains because of Elspeth's Talent.")
        ruling("2023-04-14", "The last ability will resolve before the loyalty ability that caused it to trigger. Notably, if that loyalty ability creates creature tokens, those creatures won't be on the battlefield yet to get +2/+2 and gain vigilance.")
        ruling("2023-04-14", "The set of creatures affected by Elspeth's Talent's last ability is determined as the ability resolves. Creatures you begin to control later in the turn and noncreature permanents that become creatures later in the turn won't get +2/+2 and gain vigilance.")
    }
}
