package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val VishgrazTheDoomhive = card("Vishgraz, the Doomhive") {
    manaCost = "{2}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Phyrexian Insect"
    power = 3
    toughness = 3
    oracleText = "Menace, toxic 1 (Players dealt combat damage by this creature also get a poison counter.)\n" +
        "When Vishgraz enters, create three 1/1 colorless Phyrexian Mite artifact creature tokens with " +
        "toxic 1 and \"This token can't block.\"\n" +
        "Vishgraz gets +1/+1 for each poison counter your opponents have."

    keywords(Keyword.MENACE)

    keywordAbility(KeywordAbility.toxic(1))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreatePhyrexianMite(3)
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.playerCounterCount(CounterType.POISON, Player.EachOpponent),
            toughnessBonus = DynamicAmounts.playerCounterCount(CounterType.POISON, Player.EachOpponent)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb1d33b2-9082-4043-8e52-a5c2f3a174ba.jpg?1783918162"
        ruling("2023-02-04", "If a creature with toxic deals combat damage to a creature or planeswalker, or if it deals noncombat damage, toxic has no effect and no player gets poison counters.")
        ruling("2023-02-04", "Toxic doesn't change the amount of combat damage a creature deals. For example, if a 2/2 creature with toxic 1 deals combat damage to a player, that creature will deal 2 damage. The results of that damage are the player loses 2 life and gets a poison counter.")
        ruling("2023-02-04", "Any other effects of that damage, such as life gain from lifelink, still apply.")
        ruling("2023-02-04", "Conversely, replacement effects that apply to the number of counters put on a player can modify the counters placed this way. For example, Vorinclex, Monstrous Raider's last two abilities can apply to counters placed this way.")
        ruling("2023-02-04", "The bonus Vishgraz receives due to its last ability may cause it to survive combat damage in some cases. For example, if an attacking Vishgraz is blocked by a 3/3 and another creature with toxic 1 is attacking at the same time and is unblocked, Vishgraz with deal 3 damage, receive 3 damage, and get +1/+1 at exactly the same time. The end result is that it will stay alive and be a 4/4 creature with 3 damage marked on it.")
        ruling("2023-02-04", "Damage dealt by a creature with toxic grants the same number of counters regardless of how much damage is dealt. Notably, if a replacement effect modifies the damage in some way (such as that of Gratuitous Violence), the number of counters given remains unchanged.")
        ruling("2023-02-04", "A player with ten or more poison counters loses the game. This is a state-based action and doesn't use the stack. In other words, it happens immediately and players can't respond to it, just like a player losing the game due to having 0 or less life.")
        ruling("2023-02-04", "Multiple instances of toxic are cumulative. For example, if a creature has toxic 2 and gains toxic 1 due to another effect, combat damage that creature deals to a player will cause that player to get 3 poison counters.")
    }
}
