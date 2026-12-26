package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AnimateLandGroup
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val NaturalEmergence = card("Natural Emergence") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, return a red or green enchantment you control to its owner's hand.\n" +
        "Lands you control are 2/2 creatures with first strike. They're still lands."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val candidates = gather(
                filter = GameObjectFilter.Enchantment.withAnyColor(Color.RED, Color.GREEN),
                player = Player.You
            )
            val returned = chooseExactly(
                1, from = candidates,
                prompt = "Return a red or green enchantment you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    staticAbility {
        ability = AnimateLandGroup(
            filter = GroupFilter(GameObjectFilter.Land.youControl()),
            power = 2, toughness = 2
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter(GameObjectFilter.Land.youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3eb4857-7c66-42e4-913c-97a0306366d5.jpg?1783945603"
        ruling("2009-10-01", "A noncreature permanent that turns into a creature is subject to the “summoning sickness” rule: It can only attack, and its {T} abilities can only be activated, if its controller has continuously controlled that permanent since the beginning of their most recent turn.")
        ruling("2004-10-04", "You choose the enchantment to return on resolution of the triggered ability. This is not targeted.")
    }
}
