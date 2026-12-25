package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val UncivilUnrest = card("Uncivil Unrest") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Nontoken creatures you control have riot. (They enter with your choice of a +1/+1 counter or " +
        "haste.)\n" +
        "If a creature you control with a +1/+1 counter on it would deal damage to a permanent or player, " +
        "it deals double that damage instead."

    staticAbility {
        ability = GrantKeyword(Keyword.RIOT, GroupFilter(GameObjectFilter.Creature.youControl().nontoken()))
    }

    replacementEffect(
        DoubleDamage(
            appliesTo = EventPattern.DamageEvent(
                source = GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE)
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Lorenzo Mastroianni"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31afae93-d3c7-49c3-9f00-2cd9621e0ff8.jpg?1783917279"
        ruling("2023-04-14", "The damage is dealt by the same source as the original source of damage. The doubled damage isn’t dealt by Uncivil Unrest unless it was somehow the original source of damage.")
        ruling("2023-04-14", "If damage dealt by a creature you control with a +1/+1 counter on it is being divided or assigned among multiple permanents and/or players, that damage is divided or assigned before doubling. For example, if you attack with a 5/5 creature with trample and it’s blocked by a 2/2 creature, you can assign 2 damage to the blocker and 3 damage to the defending player. Those amounts are then doubled to 4 and 6, respectively.")
        ruling("2023-04-14", "If you choose for the creature to gain haste, it gains haste indefinitely. It won’t lose it as the turn ends or as another player gains control of it.")
        ruling("2023-04-14", "If another effect (or effects) modifies how much damage your creature with a +1/+1 counter on it would deal—by preventing some of it, for example—the player being dealt damage or the controller of the permanent being dealt damage chooses the order in which any such effects (including Uncivil Unrest’s) apply. If all of the damage is prevented, Uncivil Unrest’s effect no longer applies.")
        ruling("2023-04-14", "Riot is a replacement effect. Players can’t respond to your choice of +1/+1 counter or haste, and they can’t take actions while the creature is on the battlefield without one or the other.")
    }
}
